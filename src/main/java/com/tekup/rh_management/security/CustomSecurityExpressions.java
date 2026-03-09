package com.tekup.rh_management.security;

import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component("customSecurity")
@RequiredArgsConstructor
@Slf4j
public class CustomSecurityExpressions {

    private final UserRepository userRepository;

    public boolean hasAnyRole(Authentication authentication, String... roles) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();


        for (String role : roles) {
            String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
            log.info("Looking for role: {}", roleWithPrefix);

            boolean hasRole = authorities.stream().anyMatch(auth -> {
                log.info("Comparing '{}' with '{}'", auth.getAuthority(), roleWithPrefix);
                return auth.getAuthority().equals(roleWithPrefix);
            });

            if (hasRole) {
                log.info("Found matching role: {}", roleWithPrefix);
                return true;
            }
        }
        return false;
    }

    public boolean canAccessUserProfile(Authentication authentication, Long userId) {
        if (authentication == null) {
            return false;
        }

        if (hasAnyRole(authentication, "ADMIN", "RH")) {
            return true;
        }

        User currentUser = getCurrentUser(authentication);
        return currentUser != null && currentUser.getId().equals(userId);
    }

    /**
     * Vérifie si l'utilisateur peut gérer d'autres utilisateurs
     * Basé sur le rôle extrait du token JWT
     */
    public boolean canManageUser(Authentication authentication, Long userId) {
        if (authentication == null) {
            return false;
        }

        // Seuls ADMIN et RH peuvent gérer les utilisateurs
        if (hasAnyRole(authentication, "ADMIN", "RH")) {
            return true;
        }

        // L'utilisateur peut modifier son propre profil (mais pas le supprimer)
        if (userId != null) {
            User currentUser = getCurrentUser(authentication);
            return currentUser != null && currentUser.getId().equals(userId);
        }

        return false;
    }

    /**
     * Vérifie si l'utilisateur peut accéder à une demande de congé spécifique
     * Utilise le token JWT pour déterminer les permissions
     */
    public boolean canAccessConge(Authentication authentication, Long congeId) {
        if (authentication == null) {
            return false;
        }

        // ADMIN et RH peuvent accéder à toutes les demandes
        if (hasAnyRole(authentication, "ADMIN", "RH")) {
            return true;
        }

        User currentUser = getCurrentUser(authentication);
        if (currentUser == null) {
            return false;
        }

        // EMPLOYEE peut accéder à ses propres demandes
        if (hasAnyRole(authentication, "EMPLOYEE")) {
            return true; // La logique métier dans le service vérifiera que c'est bien sa demande
        }

        // MANAGER peut accéder aux demandes de ses employés
        if (hasAnyRole(authentication, "MANAGER")) {
            return true; // La logique métier dans le service vérifiera que c'est bien un de ses employés
        }

        return false;
    }

    /**
     * Vérifie si l'utilisateur peut valider une demande en tant que manager
     * Basé sur le rôle MANAGER dans le token JWT
     */
    public boolean canValidateAsManager(Authentication authentication, Long congeId) {
        if (authentication == null) {
            return false;
        }

        // Seul le rôle MANAGER peut valider en tant que manager
        if (!hasAnyRole(authentication, "MANAGER")) {
            return false;
        }

        User currentUser = getCurrentUser(authentication);
        if (currentUser == null) {
            return false;
        }

        // La logique métier vérifiera que la demande appartient à un de ses employés
        return true;
    }

    /**
     * Vérifie si l'utilisateur peut valider une demande en tant que RH
     * Basé sur le rôle RH dans le token JWT
     */
    public boolean canValidateAsRH(Authentication authentication) {
        return hasAnyRole(authentication, "RH", "ADMIN");
    }

    /**
     * Vérifie si l'utilisateur peut créer une demande de congé
     * Basé sur les rôles EMPLOYEE ou MANAGER dans le token JWT
     */
    public boolean canCreateConge(Authentication authentication) {
        log.info("=== DEBUG canCreateConge ===");
        if (authentication == null) {
            log.info("Authentication is null");
            return false;
        }

        log.info("User: {}", authentication.getName());
        log.info("Authorities: {}", authentication.getAuthorities());

        boolean hasEmployeeRole = hasAnyRole(authentication, "EMPLOYEE");
        boolean hasManagerRole = hasAnyRole(authentication, "MANAGER");
        boolean canCreate = hasEmployeeRole || hasManagerRole;

        log.info("Has EMPLOYEE role: {}", hasEmployeeRole);
        log.info("Has MANAGER role: {}", hasManagerRole);
        log.info("Can create conge: {}", canCreate);
        log.info("============================");

        return canCreate;
    }

    /**
     * Vérifie si l'utilisateur peut voir toutes les demandes de congé
     * Basé sur les rôles RH/ADMIN dans le token JWT
     */
    public boolean canViewAllConges(Authentication authentication) {
        return hasAnyRole(authentication, "RH", "ADMIN");
    }

    /**
     * Vérifie si l'utilisateur peut voir les demandes en attente pour les managers
     * Basé sur le rôle MANAGER dans le token JWT
     */
    public boolean canViewPendingManagerConges(Authentication authentication) {
        return hasAnyRole(authentication, "MANAGER");
    }

    /**
     * Vérifie si l'utilisateur peut voir les demandes en attente pour RH
     * Basé sur les rôles RH/ADMIN dans le token JWT
     */
    public boolean canViewPendingRHConges(Authentication authentication) {
        return hasAnyRole(authentication, "RH", "ADMIN");
    }

    /**
     * Vérifie si l'utilisateur peut accéder à un bulletin de paie
     */
    public boolean canAccessBulletin(Authentication authentication, Long bulletinId) {
        if (authentication == null) {
            return false;
        }

        // ADMIN et RH peuvent accéder à tous les bulletins
        if (hasAnyRole(authentication, "ADMIN", "RH")) {
            return true;
        }

        // L'employé peut accéder à ses propres bulletins
        // La logique métier vérifiera que le bulletin lui appartient
        return hasAnyRole(authentication, "EMPLOYEE", "MANAGER");
    }

    /**
     * Vérifie si l'utilisateur peut gérer les bulletins de paie
     */
    public boolean canManageBulletins(Authentication authentication) {
        return hasAnyRole(authentication, "ADMIN", "RH");
    }

    /**
     * Vérifie si l'utilisateur peut gérer les rôles
     */
    public boolean canManageRoles(Authentication authentication) {
        return hasAnyRole(authentication, "ADMIN");
    }

    /**
     * Récupère l'utilisateur actuellement authentifié
     * Utilise le nom d'utilisateur du token JWT
     */
    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }

        try {
            return userRepository.findByUsernameWithRoles(authentication.getName()).orElse(null);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de l'utilisateur actuel: {}", e.getMessage());
            return null;
        }
    }
}
