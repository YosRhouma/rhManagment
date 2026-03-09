package com.tekup.rh_management.repositories;

import com.tekup.rh_management.entities.Notification;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    Page<Notification> findByRecipientOrderByCreatedAtDesc(User recipient, Pageable pageable);

    List<Notification> findByRecipientAndStatusOrderByCreatedAtDesc(User recipient, NotificationStatus status);

    Page<Notification> findByRecipientAndStatusOrderByCreatedAtDesc(User recipient, NotificationStatus status, Pageable pageable);

    List<Notification> findByRecipientAndTypeOrderByCreatedAtDesc(User recipient, String type);

    long countByRecipient(User recipient);

    long countByRecipientAndStatus(User recipient, NotificationStatus status);

    List<Notification> findByConge_IdOrderByCreatedAtDesc(Long congeId);
    
    List<Notification> findBySenderOrderByCreatedAtDesc(User sender);

    List<Notification> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    @Modifying
    @Query("UPDATE Notification n SET n.status = 'READ', n.readAt = :readAt WHERE n.recipient = :recipient AND n.status = 'UNREAD'")
    int markAllAsReadForUser(@Param("recipient") User recipient, @Param("readAt") LocalDateTime readAt);

    @Modifying
    @Query("UPDATE Notification n SET n.status = 'READ', n.readAt = :readAt WHERE n.id IN :ids AND n.recipient = :recipient")
    int markAsReadByIds(@Param("ids") List<Long> ids, @Param("recipient") User recipient, @Param("readAt") LocalDateTime readAt);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.createdAt < :cutoffDate")
    int deleteOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.recipient " +
           "LEFT JOIN FETCH n.sender " +
           "LEFT JOIN FETCH n.conge " +
           "WHERE n.recipient = :recipient " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findByRecipientWithDetails(@Param("recipient") User recipient);

    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.recipient " +
           "LEFT JOIN FETCH n.sender " +
           "LEFT JOIN FETCH n.conge " +
           "WHERE n.recipient = :recipient " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByRecipientWithDetails(@Param("recipient") User recipient, Pageable pageable);
}
