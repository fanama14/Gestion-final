package com.gestion.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnulerReceptionDto {
    
    @NotBlank(message = "La raison d'annulation est obligatoire")
    private String raison;
}
