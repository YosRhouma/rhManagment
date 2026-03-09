package com.tekup.rh_management.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BulletinDePaie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mois;
    private double salaireBrut;
    private double charges;
    private double salaireNet;
    private double heuresSupp;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
