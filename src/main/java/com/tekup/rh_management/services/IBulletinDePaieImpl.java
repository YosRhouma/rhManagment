package com.tekup.rh_management.services;

import com.tekup.rh_management.dto.BulletinDTO;
import com.tekup.rh_management.entities.BulletinDePaie;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.repositories.BulletinDePaieRepsitory;
import com.tekup.rh_management.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class IBulletinDePaieImpl implements BulletinDePaieService {

    @Autowired
    private BulletinDePaieRepsitory bulletinRepository;

    @Autowired
    private UserRepository userRepository;


    @Override
    @Transactional(readOnly = true)
    public List<BulletinDTO> findAllDTO() {
        List<BulletinDePaie> bulletins = bulletinRepository.findAll();
        return bulletins.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BulletinDTO> findByIdDTO(Long id) {
        Optional<BulletinDePaie> bulletin = bulletinRepository.findById(id);
        return bulletin.map(this::convertToDTO);
    }

    @Override
    public BulletinDTO saveDTO(BulletinDTO bulletinDTO) {
        // Validation obligatoire de l'utilisateur
        if (bulletinDTO.getUser_id() == null) {
            throw new IllegalArgumentException("L'ID utilisateur est obligatoire");
        }

        // Vérifier que l'utilisateur existe
        User user = userRepository.findById(bulletinDTO.getUser_id())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + bulletinDTO.getUser_id()));

        // Vérifier qu'il n'existe pas déjà un bulletin pour cet utilisateur et ce mois
        List<BulletinDePaie> existingBulletins = bulletinRepository.findByUser_IdAndMois(
                bulletinDTO.getUser_id(), bulletinDTO.getMois());

        if (!existingBulletins.isEmpty()) {
            throw new RuntimeException("Un bulletin existe déjà pour cet utilisateur et ce mois");
        }



        // Convertir DTO vers entité
        BulletinDePaie bulletin = convertToEntity(bulletinDTO);
        bulletin.setUser(user);

        // Sauvegarder
        BulletinDePaie savedBulletin = bulletinRepository.save(bulletin);
        return convertToDTO(savedBulletin);
    }

    @Override
    public BulletinDTO updateDTO(Long id, BulletinDTO bulletinDTO) {
        // Vérifier que le bulletin existe
        BulletinDePaie existingBulletin = bulletinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bulletin non trouvé avec l'ID: " + id));

        // Vérifier que l'utilisateur existe si fourni
        if (bulletinDTO.getUser_id() != null) {
            User user = userRepository.findById(bulletinDTO.getUser_id())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + bulletinDTO.getUser_id()));
            existingBulletin.setUser(user);
        }

        // Mettre à jour les données
        updateEntityFromDTO(existingBulletin, bulletinDTO);

        // Sauvegarder
        BulletinDePaie updatedBulletin = bulletinRepository.save(existingBulletin);
        return convertToDTO(updatedBulletin);
    }


    @Override
    @Transactional(readOnly = true)
    public List<BulletinDTO> findByUserIdDTO(Long userId) {
        // Vérifier que l'utilisateur existe
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        List<BulletinDePaie> bulletins = bulletinRepository.findByUser_Id(userId);
        return bulletins.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BulletinDTO> findByMoisDTO(String mois) {
        List<BulletinDePaie> bulletins = bulletinRepository.findByMois(mois);
        return bulletins.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BulletinDTO> findByUserIdAndMoisDTO(Long userId, String mois) {
        // Vérifier que l'utilisateur existe
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        List<BulletinDePaie> bulletins = bulletinRepository.findByUser_IdAndMois(userId, mois);
        return bulletins.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BulletinDTO> findByUserEmailDTO(String email) {
        List<BulletinDePaie> bulletins = bulletinRepository.findByUser_Email(email);
        return bulletins.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    private BulletinDTO convertToDTO(BulletinDePaie bulletin) {
        BulletinDTO dto = new BulletinDTO();
        dto.setId(bulletin.getId());
        dto.setUser_id(bulletin.getUser().getId());
        dto.setMois(bulletin.getMois());
        dto.setSalaireBrut(bulletin.getSalaireBrut());
        dto.setCharges(bulletin.getCharges());
        dto.setSalaireNet(bulletin.getSalaireNet());
        dto.setHeuresSupp(bulletin.getHeuresSupp());
        return dto;
    }


    private BulletinDePaie convertToEntity(BulletinDTO dto) {
        BulletinDePaie bulletin = new BulletinDePaie();
        bulletin.setMois(dto.getMois());
        bulletin.setSalaireBrut(dto.getSalaireBrut());
        bulletin.setCharges(dto.getCharges());
        bulletin.setSalaireNet(dto.getSalaireNet());
        bulletin.setHeuresSupp(dto.getHeuresSupp());
        return bulletin;
    }

    private void updateEntityFromDTO(BulletinDePaie bulletin, BulletinDTO dto) {
        if (dto.getMois() != null) {
            bulletin.setMois(dto.getMois());
        }
        if (dto.getSalaireBrut() > 0) {
            bulletin.setSalaireBrut(dto.getSalaireBrut());
        }
        if (dto.getCharges() >= 0) {
            bulletin.setCharges(dto.getCharges());
        }
        if (dto.getSalaireNet() > 0) {
            bulletin.setSalaireNet(dto.getSalaireNet());
        }
        if (dto.getHeuresSupp() >= 0) {
            bulletin.setHeuresSupp(dto.getHeuresSupp());
        }
    }

    @Override
    public void deleteDTO(Long id) {
        if (!bulletinRepository.existsById(id)) {
            throw new RuntimeException("Bulletin introuvable");
        }
        bulletinRepository.deleteById(id);
    }

}