package com.tekup.rh_management.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;

@Getter
@Setter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulletinDTO {
    private Long id;

    @NotNull(message = "L'ID utilisateur est obligatoire")
    private Long user_id;

    @NotBlank(message = "Le mois est obligatoire")
    private String mois;

    @Positive(message = "Le salaire brut doit être positif")
    private double salaireBrut;

    @PositiveOrZero(message = "Les charges doivent être positives ou nulles")
    private double charges;

    @Positive(message = "Le salaire net doit être positif")
    private double salaireNet;

    @PositiveOrZero(message = "Les heures supplémentaires doivent être positives ou nulles")
    private double heuresSupp;

}