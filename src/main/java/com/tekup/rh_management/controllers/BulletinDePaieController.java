package com.tekup.rh_management.controllers;

import com.tekup.rh_management.dto.BulletinDTO;
import com.tekup.rh_management.entities.BulletinDePaie;
import com.tekup.rh_management.services.BulletinDePaieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v0/bulletins")
public class BulletinDePaieController {

    @Autowired
    private BulletinDePaieService bulletinService;

    @GetMapping
    public ResponseEntity<List<BulletinDTO>> getAllBulletinsDTO() {
        List<BulletinDTO> bulletins = bulletinService.findAllDTO();
        return ResponseEntity.ok(bulletins);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<BulletinDTO> getBulletinByIdDTO(@PathVariable Long id) {
        Optional<BulletinDTO> bulletin = bulletinService.findByIdDTO(id);
        return bulletin.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BulletinDTO> createBulletinDTO(@RequestBody BulletinDTO bulletinDTO) {
        try {
            BulletinDTO savedBulletin = bulletinService.saveDTO(bulletinDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBulletin);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/id/{id}")
    public ResponseEntity<BulletinDTO> updateBulletinDTO(
            @PathVariable Long id,
            @RequestBody BulletinDTO bulletinDTO) {
        try {
            BulletinDTO updatedBulletin = bulletinService.updateDTO(id, bulletinDTO);
            return ResponseEntity.ok(updatedBulletin);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BulletinDTO>> getBulletinsByUserIdDTO(@PathVariable Long userId) {
        List<BulletinDTO> bulletins = bulletinService.findByUserIdDTO(userId);
        return ResponseEntity.ok(bulletins);
    }


    @GetMapping("/mois/{mois}")
    public ResponseEntity<List<BulletinDTO>> getBulletinsByMoisDTO(@PathVariable String mois) {
        List<BulletinDTO> bulletins = bulletinService.findByMoisDTO(mois);
        return ResponseEntity.ok(bulletins);
    }

    @GetMapping("/user/{userId}/mois/{mois}")
    public ResponseEntity<List<BulletinDTO>> getBulletinsByUserIdAndMoisDTO(
            @PathVariable Long userId,
            @PathVariable String mois) {
        List<BulletinDTO> bulletins = bulletinService.findByUserIdAndMoisDTO(userId, mois);
        return ResponseEntity.ok(bulletins);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<BulletinDTO>> getBulletinsByUserEmailDTO(@PathVariable String email) {
        List<BulletinDTO> bulletins = bulletinService.findByUserEmailDTO(email);
        return ResponseEntity.ok(bulletins);
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<Void> deleteBulletin(@PathVariable Long id) {
        try {
            bulletinService.deleteDTO(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

}