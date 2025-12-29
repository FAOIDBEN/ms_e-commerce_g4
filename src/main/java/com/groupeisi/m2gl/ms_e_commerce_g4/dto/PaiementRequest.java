package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class PaiementRequest {
    
    @NotBlank(message = "Le téléphone client est obligatoire")
    @Pattern(regexp = "^\\+221[0-9]{9}$", 
             message = "Format téléphone invalide. Exemple: +221771234567")
    private String telephoneClient;
    
    private String telephoneMarchand;
    private String compteMarchandUuid;
    
    @Positive(message = "Le montant doit être positif")
    @Min(value = 100, message = "Le montant minimum est 100 FCFA")
    private Float montant;
    
    private String referenceCommande;
    private String description;
    
    // GETTERS ET SETTERS
    public String getTelephoneClient() { 
        return telephoneClient; 
    }
    
    public void setTelephoneClient(String telephoneClient) { 
        this.telephoneClient = telephoneClient; 
    }
    
    public String getTelephoneMarchand() { 
        return telephoneMarchand; 
    }
    
    public void setTelephoneMarchand(String telephoneMarchand) { 
        this.telephoneMarchand = telephoneMarchand; 
    }
    
    public String getCompteMarchandUuid() { 
        return compteMarchandUuid; 
    }
    
    public void setCompteMarchandUuid(String compteMarchandUuid) { 
        this.compteMarchandUuid = compteMarchandUuid; 
    }
    
    public Float getMontant() { 
        return montant; 
    }
    
    public void setMontant(Float montant) { 
        this.montant = montant; 
    }
    
    public String getReferenceCommande() { 
        return referenceCommande; 
    }
    
    public void setReferenceCommande(String referenceCommande) { 
        this.referenceCommande = referenceCommande; 
    }
    
    public String getDescription() { 
        return description; 
    }
    
    public void setDescription(String description) { 
        this.description = description; 
    }
    
    @AssertTrue(message = "Vous devez fournir soit le téléphone marchand, soit l'UUID du compte marchand")
    public boolean isMarchandInfoValid() {
        return (telephoneMarchand != null && !telephoneMarchand.isEmpty()) 
               != (compteMarchandUuid != null && !compteMarchandUuid.isEmpty());
    }
    
    public boolean isUsingUuid() {
        return compteMarchandUuid != null && !compteMarchandUuid.isEmpty();
    }
}