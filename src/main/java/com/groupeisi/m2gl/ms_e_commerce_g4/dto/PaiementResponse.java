package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaiementResponse {
    
    private boolean success;
    private String message;
    private String transactionId;
    private Float nouveauSoldeClient;
    
    // Méthodes factory pour faciliter la création
    public static PaiementResponse success(String message, String transactionId, Float nouveauSolde) {
        return new PaiementResponse(true, message, transactionId, nouveauSolde);
    }
    
    public static PaiementResponse error(String message) {
        return new PaiementResponse(false, message, null, null);
    }
}