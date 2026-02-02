package com.gestion.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContesterReceptionDto {
    
    @NotBlank(message = "Le commentaire est obligatoire")
    private String commentaire;
}
