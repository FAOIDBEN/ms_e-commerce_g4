package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PaiementRequest {
    
    @NotBlank(message = "Le téléphone client est obligatoire")
    @Pattern(regexp = "^\\+221[0-9]{9}$", 
             message = "Format téléphone invalide. Exemple: +221771234567")
    private String telephoneClient;
    
    // On garde les deux options, mais une seule doit être remplie
    private String telephoneMarchand;
    
    private String compteMarchandUuid;
    
    @Positive(message = "Le montant doit être positif")
    @Min(value = 100, message = "Le montant minimum est 100 FCFA")
    private Float montant;
    
    private String referenceCommande;
    private String description;
    
    // Validation personnalisée : un seul des deux champs doit être rempli
    @AssertTrue(message = "Vous devez fournir soit le téléphone marchand, soit l'UUID du compte marchand")
    public boolean isMarchandInfoValid() {
        // Un seul des deux doit être rempli (XOR logique)
        return (telephoneMarchand != null && !telephoneMarchand.isEmpty()) 
               != (compteMarchandUuid != null && !compteMarchandUuid.isEmpty());
    }
    
    // Vérifie si on utilise l'UUID
    public boolean isUsingUuid() {
        return compteMarchandUuid != null && !compteMarchandUuid.isEmpty();
    }
}