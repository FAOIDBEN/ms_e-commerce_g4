package com.groupeisi.m2gl.ms_e_commerce_g4.service;

import com.groupeisi.m2gl.ms_e_commerce_g4.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class PaiementService {
    
    private static final Logger log = LoggerFactory.getLogger(PaiementService.class);
    
    private final TrxEngineClient trxEngineClient;
    
    public PaiementService(TrxEngineClient trxEngineClient) {
        this.trxEngineClient = trxEngineClient;
    }
    
    /**
     * Méthode principale pour effectuer un paiement
     */
    public PaiementResponse effectuerPaiement(PaiementRequest request) {
        if (request.isUsingUuid()) {
            return effectuerPaiementAvecUuid(request);
        } else {
            return effectuerPaiementAvecTelephone(request);
        }
    }
    
    /**
     * Paiement avec téléphone marchand
     */
    private PaiementResponse effectuerPaiementAvecTelephone(PaiementRequest request) {
        log.info("💸 Début paiement avec téléphone: {} FCFA de {} vers {}", 
                 request.getMontant(), 
                 request.getTelephoneClient(), 
                 request.getTelephoneMarchand());
        
        try {
            // 1. Récupérer le compte client
            Map<String, Object> compteClientResp = trxEngineClient.getCompteByPhone(request.getTelephoneClient());
            
            if (!trxEngineClient.isCompteValide(compteClientResp)) {
                log.warn("❌ Compte client invalide ou désactivé: {}", request.getTelephoneClient());
                return PaiementResponse.error("Compte client invalide ou désactivé");
            }
            
            // 2. Récupérer le compte marchand par téléphone
            Map<String, Object> compteMarchandResp = trxEngineClient.getCompteByPhone(request.getTelephoneMarchand());
            
            if (!trxEngineClient.isCompteValide(compteMarchandResp)) {
                log.warn("❌ Compte marchand invalide ou désactivé: {}", request.getTelephoneMarchand());
                return PaiementResponse.error("Compte marchand invalide ou désactivé");
            }
            
            // 3. Extraire les UUIDs des comptes
            String uuidClient = trxEngineClient.extractCompteUuid(compteClientResp);
            String uuidMarchand = trxEngineClient.extractCompteUuid(compteMarchandResp);
            
            return effectuerTransfert(uuidClient, uuidMarchand, request.getMontant(), compteClientResp);
            
        } catch (RuntimeException e) {
            log.error("💥 Erreur lors du paiement avec téléphone: {}", e.getMessage());
            return PaiementResponse.error("Erreur technique: " + e.getMessage());
        } catch (Exception e) {
            log.error("💥 Erreur inattendue: {}", e.getMessage(), e);
            return PaiementResponse.error("Erreur système. Veuillez réessayer.");
        }
    }
    
    /**
     * Paiement avec UUID du compte marchand
     */
    private PaiementResponse effectuerPaiementAvecUuid(PaiementRequest request) {
        log.info("💸 Début paiement avec UUID: {} FCFA de {} vers UUID {}", 
                 request.getMontant(), 
                 request.getTelephoneClient(), 
                 request.getCompteMarchandUuid());
        
        try {
            // 1. Récupérer le compte client
            Map<String, Object> compteClientResp = trxEngineClient.getCompteByPhone(request.getTelephoneClient());
            
            if (!trxEngineClient.isCompteValide(compteClientResp)) {
                log.warn("❌ Compte client invalide ou désactivé: {}", request.getTelephoneClient());
                return PaiementResponse.error("Compte client invalide ou désactivé");
            }
            
            // 2. Extraire l'UUID du client
            String uuidClient = trxEngineClient.extractCompteUuid(compteClientResp);
            String uuidMarchand = request.getCompteMarchandUuid();
            
            // 3. Vérifier que l'UUID marchand est valide
            try {
                UUID.fromString(uuidMarchand); // Vérifie le format
            } catch (IllegalArgumentException e) {
                return PaiementResponse.error("UUID du compte marchand invalide");
            }
            
            return effectuerTransfert(uuidClient, uuidMarchand, request.getMontant(), compteClientResp);
            
        } catch (RuntimeException e) {
            log.error("💥 Erreur lors du paiement avec UUID: {}", e.getMessage());
            return PaiementResponse.error("Erreur technique: " + e.getMessage());
        } catch (Exception e) {
            log.error("💥 Erreur inattendue avec UUID: {}", e.getMessage(), e);
            return PaiementResponse.error("Erreur système. Veuillez réessayer.");
        }
    }
    
    /**
     * Méthode commune pour effectuer le transfert
     */
    private PaiementResponse effectuerTransfert(String uuidClient, String uuidMarchand, Float montant, 
                                                Map<String, Object> compteClientResp) {
        log.info("✅ UUID Client: {}, UUID Marchand: {}", uuidClient, uuidMarchand);
        
        // 4. Préparer le transfert pour Trx-engine
        TransfertDto transfertDto = new TransfertDto();
        transfertDto.setCompteEmetteur(UUID.fromString(uuidClient));
        transfertDto.setCompteRecepteur(UUID.fromString(uuidMarchand));
        transfertDto.setMontant(montant);
        
        // 5. Effectuer le transfert via Trx-engine
        Map<String, Object> transfertResp = trxEngineClient.effectuerTransfert(transfertDto);
        
        // 6. Vérifier si le transfert a réussi
        if (transfertResp != null && 
            Boolean.TRUE.equals(transfertResp.get("success"))) {
            
            String transactionId = generateTransactionId();
            log.info("🎉 Paiement réussi! Transaction ID: {}", transactionId);
            
            // 7. Calculer le nouveau solde (simulation)
            Float nouveauSolde = calculateNouveauSolde(compteClientResp, montant);
            
            return PaiementResponse.success(
                "Paiement effectué avec succès",
                transactionId,
                nouveauSolde
            );
            
        } else {
            String errorMsg = "Échec du paiement";
            if (transfertResp != null && transfertResp.containsKey("message")) {
                errorMsg = errorMsg + ": " + transfertResp.get("message");
            }
            log.error("❌ {}", errorMsg);
            return PaiementResponse.error(errorMsg);
        }
    }
    
    /**
     * Génère un ID de transaction unique
     */
    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + 
               UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Calcule le nouveau solde du client (simulation)
     */
    @SuppressWarnings("unchecked")
    private Float calculateNouveauSolde(Map<String, Object> compteResp, Float montant) {
        try {
            if (compteResp != null && 
                compteResp.containsKey("data") && 
                compteResp.get("data") instanceof Map) {
                
                Map<String, Object> data = (Map<String, Object>) compteResp.get("data");
                if (data.containsKey("solde") && data.get("solde") instanceof Number) {
                    Float soldeActuel = ((Number) data.get("solde")).floatValue();
                    return soldeActuel - montant;
                }
            }
        } catch (Exception e) {
            log.warn("⚠️ Impossible de calculer le nouveau solde: {}", e.getMessage());
        }
        return null; // Retourne null si on ne peut pas calculer
    }
    
    /**
     * Vérifie la disponibilité de Trx-engine
     */
    public boolean isTrxEngineAvailable() {
        try {
            // Test simple pour vérifier si Trx-engine répond
            trxEngineClient.getCompteByPhone("+221771234567"); // Utilise un vrai numéro
            return true;
        } catch (Exception e) {
            // Vérifie si c'est une erreur 404 (normal) vs une erreur de connexion
            if (e.getMessage() != null && 
                (e.getMessage().contains("404") || e.getMessage().contains("Utilisateur non trouve"))) {
                // 404 signifie que Trx-engine répond, mais l'utilisateur n'existe pas
                // C'est NORMAL pour notre test
                return true;
            }
            log.warn("⚠️ Trx-engine indisponible: {}", e.getMessage());
            return false;
        }
    }
}