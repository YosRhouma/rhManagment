package com.tekup.rh_management.repositories;

import com.tekup.rh_management.entities.Conges;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.enums.CongeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CongesRepository extends JpaRepository<Conges, Long> {
    
    List<Conges> findByEmployeeOrderByCreatedAtDesc(User employee);
    List<Conges> findByEmployee_IdOrderByCreatedAtDesc(Long employeeId);
    List<Conges> findByStatusOrderByCreatedAtDesc(CongeStatus status);

    @Query("SELECT c FROM Conges c WHERE c.status = 'PENDING' ORDER BY c.createdAt ASC")
    List<Conges> findPendingForManagerValidation();

    @Query("SELECT c FROM Conges c WHERE c.status = 'ACCEPTED_BY_MANAGER' ORDER BY c.managerValidatedAt ASC")
    List<Conges> findPendingForRHValidation();

    List<Conges> findByEmployeeAndStatusOrderByCreatedAtDesc(User employee, CongeStatus status);

    List<Conges> findByManagerOrderByManagerValidatedAtDesc(User manager);

    List<Conges> findByRhOrderByRhValidatedAtDesc(User rh);

    @Query("SELECT c FROM Conges c WHERE c.employee = :employee " +
           "AND c.status IN ('ACCEPTED_BY_MANAGER', 'APPROVED_BY_RH') " +
           "AND ((c.dateDebut <= :dateFin AND c.dateFin >= :dateDebut))")
    List<Conges> findConflictingConges(@Param("employee") User employee,
                                      @Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin") LocalDate dateFin);

    @Query("SELECT c FROM Conges c " +
           "LEFT JOIN FETCH c.employee e " +
           "LEFT JOIN FETCH e.manager " +
           "LEFT JOIN FETCH c.manager " +
           "LEFT JOIN FETCH c.rh " +
           "WHERE c.id = :id")
    Optional<Conges> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT COALESCE(SUM(c.nombreJours), 0) FROM Conges c " +
           "WHERE c.employee = :employee " +
           "AND c.status = 'APPROVED_BY_RH' " +
           "AND YEAR(c.dateDebut) = :year")
    int countApprovedDaysForEmployeeInYear(@Param("employee") User employee, @Param("year") int year);
    
    @Query("SELECT c FROM Conges c WHERE c.dateDebut <= :dateFin AND c.dateFin >= :dateDebut " +
           "ORDER BY c.dateDebut ASC")
    List<Conges> findCongesInPeriod(@Param("dateDebut") LocalDate dateDebut, 
                                   @Param("dateFin") LocalDate dateFin);
}
