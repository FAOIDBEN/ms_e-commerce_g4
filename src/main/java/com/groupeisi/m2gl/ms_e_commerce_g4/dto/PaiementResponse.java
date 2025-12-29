package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

public class PaiementResponse {
    
    private boolean success;
    private String message;
    private String transactionId;
    private Float nouveauSoldeClient;
    
    // Constructeurs
    public PaiementResponse() {
    }
    
    public PaiementResponse(boolean success, String message, String transactionId, Float nouveauSoldeClient) {
        this.success = success;
        this.message = message;
        this.transactionId = transactionId;
        this.nouveauSoldeClient = nouveauSoldeClient;
    }
    
    // GETTERS ET SETTERS
    public boolean isSuccess() { 
        return success; 
    }
    
    public void setSuccess(boolean success) { 
        this.success = success; 
    }
    
    public String getMessage() { 
        return message; 
    }
    
    public void setMessage(String message) { 
        this.message = message; 
    }
    
    public String getTransactionId() { 
        return transactionId; 
    }
    
    public void setTransactionId(String transactionId) { 
        this.transactionId = transactionId; 
    }
    
    public Float getNouveauSoldeClient() { 
        return nouveauSoldeClient; 
    }
    
    public void setNouveauSoldeClient(Float nouveauSoldeClient) { 
        this.nouveauSoldeClient = nouveauSoldeClient; 
    }
    
    // Méthodes factory pour faciliter la création
    public static PaiementResponse success(String message, String transactionId, Float nouveauSolde) {
        return new PaiementResponse(true, message, transactionId, nouveauSolde);
    }
    
    public static PaiementResponse error(String message) {
        return new PaiementResponse(false, message, null, null);
    }
}