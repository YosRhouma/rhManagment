package com.tekup.rh_management.services;

import com.tekup.rh_management.dto.BulletinDTO;
import com.tekup.rh_management.entities.BulletinDePaie;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface BulletinDePaieService {

    // Nouvelles méthodes avec DTOs
    List<BulletinDTO> findAllDTO();
    Optional<BulletinDTO> findByIdDTO(Long id);
    BulletinDTO saveDTO(BulletinDTO bulletinDTO);
    BulletinDTO updateDTO(Long id, BulletinDTO bulletinDTO);
    List<BulletinDTO> findByUserIdDTO(Long userId);
    List<BulletinDTO> findByMoisDTO(String mois);
    List<BulletinDTO> findByUserIdAndMoisDTO(Long userId, String mois);
    List<BulletinDTO> findByUserEmailDTO(String email);
    void deleteDTO(Long id);
}