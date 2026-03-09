
package com.tekup.rh_management.repositories;
import com.tekup.rh_management.entities.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameContainingIgnoreCase(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole_Name(String roleName);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u LEFT JOIN FETCH u.role WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(String username);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u LEFT JOIN FETCH u.role")
    List<User> findAllWithRoles();

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u LEFT JOIN FETCH u.role WHERE u.id = :id")
    Optional<User> findByIdWithRoles(Long id);


    
    List<User> findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(
            String firstname, String lastname);
    
    List<User> findByPoste(String poste);
    
    List<User> findByPosteContainingIgnoreCase(String poste);
    
    @Query("SELECT u FROM User u WHERE u.salaireBrut BETWEEN :minSalaire AND :maxSalaire")
    List<User> findBySalaireBrutBetween(@Param("minSalaire") Double minSalaire, 
                                       @Param("maxSalaire") Double maxSalaire);
    
    @Query("SELECT u FROM User u WHERE u.soldeConge < :seuil")
    List<User> findBySoldeCongeBelow(@Param("seuil") Double seuil);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.firstname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.poste) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> searchUsers(@Param("searchTerm") String searchTerm);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.role WHERE u.role.name = 'ROLE_MANAGER'")
    List<User> findAllManagers();

}