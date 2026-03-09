package com.tekup.rh_management.services;

import com.tekup.rh_management.dto.*;
import com.tekup.rh_management.entities.Conges;
import com.tekup.rh_management.entities.Notification;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.enums.NotificationStatus;
import com.tekup.rh_management.repositories.NotificationRepository;
import com.tekup.rh_management.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public void notifyCongeCreated(Conges conge) {

        String employeeMessage = "Votre demande de congé du " + conge.getDateDebut() + " au " + conge.getDateFin() + " a été créée et est en attente de validation.";
        sendAndSaveNotification(
                NotificationMessage.TYPE_CONGE_CREATED,
                "Demande de congé créée",
                employeeMessage,
                conge.getEmployee(),
                null,
                conge,
                null
        );

        if (conge.getEmployee().getManager() != null) {
            String managerMessage = "Une nouvelle demande de congé de " + conge.getEmployee().getUsername() + " est en attente de votre validation.";
            sendAndSaveNotification(
                    NotificationMessage.TYPE_CONGE_CREATED,
                    "Nouvelle demande de congé",
                    managerMessage,
                    conge.getEmployee().getManager(),
                    conge.getEmployee(),
                    conge,
                    null
            );
        } else {
            notifyManagers(conge, "Nouvelle demande de congé",
                    "Une nouvelle demande de congé de " + conge.getEmployee().getUsername() +
                    " est en attente de validation (employé sans manager assigné).");
        }
    }

    public void notifyManagerValidation(Conges conge, boolean approved) {
        
        String type = approved ? NotificationMessage.TYPE_CONGE_VALIDATED_BY_MANAGER : 
                                NotificationMessage.TYPE_CONGE_REJECTED_BY_MANAGER;
        String title = approved ? "Demande approuvée par le manager" : "Demande rejetée par le manager";
        String message = approved ? 
                "Votre demande de congé a été approuvée par votre manager et est maintenant en attente de validation RH." :
                "Votre demande de congé a été rejetée par votre manager.";

        NotificationMessage employeeNotification = NotificationMessage.builder()
                .type(type)
                .title(title)
                .message(message)
                .congeId(conge.getId())
                .employeeName(conge.getEmployee().getUsername())
                .status(conge.getStatus().getDescription())
                .timestamp(LocalDateTime.now())
                .build();

        sendNotificationToUser(conge.getEmployee().getUsername(), employeeNotification);

        if (approved) {
            notifyRH(conge, "Demande en attente de validation RH",
                    "Une demande de congé de " + conge.getEmployee().getUsername() +
                    " approuvée par le manager est en attente de votre validation finale.");
        }
    }

    public void notifyRHValidation(Conges conge, boolean approved) {
        
        String type = approved ? NotificationMessage.TYPE_CONGE_APPROVED_BY_RH : 
                                NotificationMessage.TYPE_CONGE_REJECTED_BY_RH;
        String title = approved ? "Demande approuvée définitivement" : "Demande rejetée par les RH";
        String message = approved ? 
                "Votre demande de congé a été approuvée définitivement par les RH." :
                "Votre demande de congé a été rejetée par les RH.";
        
        NotificationMessage employeeNotification = NotificationMessage.builder()
                .type(type)
                .title(title)
                .message(message)
                .congeId(conge.getId())
                .employeeName(conge.getEmployee().getUsername())
                .status(conge.getStatus().getDescription())
                .timestamp(LocalDateTime.now())
                .build();
        
        sendNotificationToUser(conge.getEmployee().getUsername(), employeeNotification);

        if (conge.getManager() != null) {
            NotificationMessage managerNotification = NotificationMessage.builder()
                    .type(type)
                    .title("Décision RH sur demande de congé")
                    .message("La demande de congé de " + conge.getEmployee().getUsername() +
                            " que vous aviez approuvée a été " + (approved ? "approuvée" : "rejetée") + " par les RH.")
                    .congeId(conge.getId())
                    .employeeName(conge.getEmployee().getUsername())
                    .status(conge.getStatus().getDescription())
                    .timestamp(LocalDateTime.now())
                    .build();

            sendNotificationToUser(conge.getManager().getUsername(), managerNotification);
        }
    }

    private void sendNotificationToUser(String username, NotificationMessage notification) {
        try{
            messagingTemplate.convertAndSendToUser(username, "/queue/notifications", notification);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de notification WebSocket à l'utilisateur {}: {}", username, e.getMessage());
        }
    }

    private String getEmployeeNameSafely(Conges conge) {
        try {
            return conge.getEmployee().getUsername();
        } catch (Exception e) {
            log.debug("Impossible d'accéder au nom de l'employé (lazy loading): {}", e.getMessage());
            return "Employé";
        }
    }

    private Notification saveNotification(String type, String title, String message, User recipient, User sender, Conges conge, String metadata) {
        Notification notification = Notification.builder()
                .type(type)
                .title(title)
                .message(message)
                .recipient(recipient)
                .sender(sender)
                .conge(conge)
                .metadata(metadata)
                .status(NotificationStatus.UNREAD)
                .createdAt(LocalDateTime.now())
                .build();

        Notification saved = notificationRepository.save(notification);
        saved.markAsSent();
        notificationRepository.save(saved);

        try {
            log.debug("Notification sauvegardée en base: ID={}, destinataire={}", saved.getId(), recipient.getUsername());
        } catch (Exception e) {
            log.debug("Notification sauvegardée en base: ID={}, destinataire=<lazy-loaded>", saved.getId());
        }
        return saved;
    }

    private void sendAndSaveNotification(String type, String title, String message, User recipient, User sender, Conges conge, String metadata) {
        saveNotification(type, title, message, recipient, sender, conge, metadata);

        NotificationMessage wsMessage = NotificationMessage.builder()
                .type(type)
                .title(title)
                .message(message)
                .congeId(conge != null ? conge.getId() : null)
                .employeeName(conge != null ? getEmployeeNameSafely(conge) : null)
                .status(conge != null ? conge.getStatus().getDescription() : null)
                .timestamp(LocalDateTime.now())
                .build();

        try {
            sendNotificationToUser(recipient.getUsername(), wsMessage);
        } catch (Exception e) {
            log.error("Erreur lors de l'accès au nom d'utilisateur du destinataire: {}", e.getMessage());
        }
    }

    private void notifyManagers(Conges conge, String title, String message) {
        List<User> managers = userRepository.findByRole_Name("ROLE_MANAGER");

        for (User manager : managers) {
            sendAndSaveNotification(
                    NotificationMessage.TYPE_CONGE_CREATED,
                    title,
                    message,
                    manager,
                    conge.getEmployee(),
                    conge,
                    null
            );
        }
    }

    private void notifyRH(Conges conge, String title, String message) {
        List<User> rhUsers = userRepository.findByRole_Name("ROLE_RH");
        
        for (User rh : rhUsers) {
            NotificationMessage notification = NotificationMessage.builder()
                    .type(NotificationMessage.TYPE_CONGE_VALIDATED_BY_MANAGER)
                    .title(title)
                    .message(message)
                    .congeId(conge.getId())
                    .employeeName(conge.getEmployee().getUsername())
                    .status(conge.getStatus().getDescription())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            sendNotificationToUser(rh.getUsername(), notification);
        }
    }


    public NotificationResponse createNotification(NotificationRequest request, User sender) {
        User recipient = userRepository.findById(request.getRecipientId())
                .orElseThrow(() -> new IllegalArgumentException("Destinataire non trouvé avec l'ID: " + request.getRecipientId()));

        Conges conge = null;

        Notification notification = saveNotification(
                request.getType(),
                request.getTitle(),
                request.getMessage(),
                recipient,
                sender,
                conge,
                request.getMetadata()
        );

        NotificationMessage wsMessage = NotificationMessage.builder()
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .congeId(request.getCongeId())
                .timestamp(LocalDateTime.now())
                .build();

        sendNotificationToUser(recipient.getUsername(), wsMessage);

        return convertToResponse(notification);
    }

    public NotificationResponse createNotification(NotificationRequest request, Long senderId) {
        User sender = null;
        if (senderId != null) {
            sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new IllegalArgumentException("Expéditeur non trouvé avec l'ID: " + senderId));
        }

        return createNotification(request, sender);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications(User user) {
        List<Notification> notifications = notificationRepository.findByRecipientWithDetails(user);
        return notifications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications(Long userId) {
        if (userId == null) {
            // Return all notifications if no userId specified
            List<Notification> notifications = notificationRepository.findAll();
            return notifications.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + userId));
        return getUserNotifications(user);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(User user, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByRecipientWithDetails(user, pageable);
        return notifications.map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        if (userId == null) {
            // Return all notifications if no userId specified
            Page<Notification> notifications = notificationRepository.findAll(pageable);
            return notifications.map(this::convertToResponse);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + userId));
        return getUserNotifications(user, pageable);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(User user) {
        List<Notification> notifications = notificationRepository.findByRecipientAndStatusOrderByCreatedAtDesc(user, NotificationStatus.UNREAD);
        return notifications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long userId) {
        if (userId == null) {
            // Return all notifications if no userId specified (simplified for now)
            List<Notification> notifications = notificationRepository.findAll();
            return notifications.stream()
                    .filter(n -> n.getStatus() == NotificationStatus.UNREAD)
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + userId));
        return getUnreadNotifications(user);
    }

    public NotificationResponse markAsRead(Long notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification non trouvée"));

        if (user != null && !notification.getRecipient().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier cette notification");
        }

        notification.markAsRead();
        Notification updated = notificationRepository.save(notification);

        return convertToResponse(updated);
    }

    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification non trouvée"));

        // If userId is provided, check if it matches the recipient
        if (userId != null && !notification.getRecipient().getId().equals(userId)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier cette notification");
        }

        notification.markAsRead();
        Notification updated = notificationRepository.save(notification);

        return convertToResponse(updated);
    }

    public int markAllAsRead(User user) {
        return notificationRepository.markAllAsReadForUser(user, LocalDateTime.now());
    }

    public int markAllAsRead(Long userId) {
        if (userId == null) {
            // Mark all notifications as read if no userId specified
            List<Notification> allNotifications = notificationRepository.findAll();
            int count = 0;
            for (Notification notification : allNotifications) {
                if (notification.getStatus() == NotificationStatus.UNREAD) {
                    notification.markAsRead();
                    notificationRepository.save(notification);
                    count++;
                }
            }
            return count;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + userId));
        return markAllAsRead(user);
    }

    @Transactional(readOnly = true)
    public NotificationSummary getNotificationSummary(User user) {
        long total = notificationRepository.countByRecipient(user);
        long unread = notificationRepository.countByRecipientAndStatus(user, NotificationStatus.UNREAD);
        long read = notificationRepository.countByRecipientAndStatus(user, NotificationStatus.READ);
        long archived = notificationRepository.countByRecipientAndStatus(user, NotificationStatus.ARCHIVED);

        double readPercentage = total > 0 ? (double) read / total * 100 : 0;

        return NotificationSummary.builder()
                .totalNotifications(total)
                .unreadNotifications(unread)
                .readNotifications(read)
                .archivedNotifications(archived)
                .readPercentage(readPercentage)
                .build();
    }

    @Transactional(readOnly = true)
    public NotificationSummary getNotificationSummary(Long userId) {
        if (userId == null) {
            // Return summary for all notifications if no userId specified
            long total = notificationRepository.count();
            List<Notification> allNotifications = notificationRepository.findAll();

            long unread = allNotifications.stream().mapToLong(n -> n.getStatus() == NotificationStatus.UNREAD ? 1 : 0).sum();
            long read = allNotifications.stream().mapToLong(n -> n.getStatus() == NotificationStatus.READ ? 1 : 0).sum();
            long archived = allNotifications.stream().mapToLong(n -> n.getStatus() == NotificationStatus.ARCHIVED ? 1 : 0).sum();

            double readPercentage = total > 0 ? (double) read / total * 100 : 0;

            return NotificationSummary.builder()
                    .totalNotifications(total)
                    .unreadNotifications(unread)
                    .readNotifications(read)
                    .archivedNotifications(archived)
                    .readPercentage(readPercentage)
                    .build();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + userId));
        return getNotificationSummary(user);
    }

    private NotificationResponse convertToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .sentAt(notification.getSentAt())
                .recipientId(notification.getRecipient().getId())
                .recipientUsername(notification.getRecipient().getUsername())
                .senderId(notification.getSender() != null ? notification.getSender().getId() : null)
                .senderUsername(notification.getSender() != null ? notification.getSender().getUsername() : null)
                .congeId(notification.getConge() != null ? notification.getConge().getId() : null)
                .congeType(notification.getConge() != null ? notification.getConge().getType() : null)
                .metadata(notification.getMetadata())
                .isRead(notification.isRead())
                .isRecent(notification.getCreatedAt().isAfter(LocalDateTime.now().minusHours(24)))
                .build();
    }
}
