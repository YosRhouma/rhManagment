package com.tekup.rh_management.repositories;

import com.tekup.rh_management.entities.BulletinDePaie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulletinDePaieRepsitory extends JpaRepository<BulletinDePaie, Long> {

    List<BulletinDePaie> findByUser_Id(Long userId);

    List<BulletinDePaie> findByMois(String mois);

    List<BulletinDePaie> findByUser_IdAndMois(Long userId, String mois);

    List<BulletinDePaie> findByUser_Email(String email);
}
