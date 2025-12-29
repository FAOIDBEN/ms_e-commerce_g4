package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

import java.util.UUID;

public class TransfertDto {
    private UUID compteEmetteur;    // UUID du client
    private UUID compteRecepteur;   // UUID du marchand
    private Float montant;
    
    // Constructeurs
    public TransfertDto() {
    }
    
    public TransfertDto(UUID compteEmetteur, UUID compteRecepteur, Float montant) {
        this.compteEmetteur = compteEmetteur;
        this.compteRecepteur = compteRecepteur;
        this.montant = montant;
    }
    
    // GETTERS ET SETTERS
    public UUID getCompteEmetteur() { 
        return compteEmetteur; 
    }
    
    public void setCompteEmetteur(UUID compteEmetteur) { 
        this.compteEmetteur = compteEmetteur; 
    }
    
    public UUID getCompteRecepteur() { 
        return compteRecepteur; 
    }
    
    public void setCompteRecepteur(UUID compteRecepteur) { 
        this.compteRecepteur = compteRecepteur; 
    }
    
    public Float getMontant() { 
        return montant; 
    }
    
    public void setMontant(Float montant) { 
        this.montant = montant; 
    }
}