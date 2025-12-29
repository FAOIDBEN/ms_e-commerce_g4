package com.groupeisi.m2gl.ms_e_commerce_g4.controller;

import com.groupeisi.m2gl.ms_e_commerce_g4.dto.PaiementRequest;
import com.groupeisi.m2gl.ms_e_commerce_g4.dto.PaiementResponse;
import com.groupeisi.m2gl.ms_e_commerce_g4.service.PaiementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "API pour les paiements entre clients et marchands")
public class PaiementController {
    
    private final PaiementService paiementService;
    
    @PostMapping
    @Operation(summary = "Effectuer un paiement", 
               description = "Effectue un paiement d'un client vers un marchand. " +
                           "Fournir soit le téléphone marchand, soit l'UUID du compte marchand.")
    public ResponseEntity<PaiementResponse> effectuerPaiement(
            @Valid @RequestBody PaiementRequest paiementRequest) {
        
        if (paiementRequest.isUsingUuid()) {
            log.info("📥 Requête de paiement avec UUID reçue: {} → UUID {} ({} FCFA)", 
                     paiementRequest.getTelephoneClient(),
                     paiementRequest.getCompteMarchandUuid(),
                     paiementRequest.getMontant());
        } else {
            log.info("📥 Requête de paiement avec téléphone reçue: {} → {} ({} FCFA)", 
                     paiementRequest.getTelephoneClient(),
                     paiementRequest.getTelephoneMarchand(),
                     paiementRequest.getMontant());
        }
        
        PaiementResponse response = paiementService.effectuerPaiement(paiementRequest);
        
        HttpStatus status = response.isSuccess() 
                ? HttpStatus.OK 
                : HttpStatus.BAD_REQUEST;
        
        log.info("📤 Réponse envoyée: {} - {}", status, response.getMessage());
        
        return ResponseEntity.status(status).body(response);
    }
    
    @GetMapping("/health")
    @Operation(summary = "Vérifier la santé du service",
               description = "Vérifie si le service ecommerce et Trx-engine sont disponibles")
    public ResponseEntity<HealthResponse> healthCheck() {
        boolean trxEngineAvailable = paiementService.isTrxEngineAvailable();
        
        HealthResponse response = new HealthResponse(
            "Ecommerce Service",
            "UP",
            trxEngineAvailable ? "CONNECTED" : "DISCONNECTED"
        );
        
        HttpStatus status = trxEngineAvailable 
                ? HttpStatus.OK 
                : HttpStatus.SERVICE_UNAVAILABLE;
        
        return ResponseEntity.status(status).body(response);
    }
    
    // Classe interne pour la réponse health
    public static class HealthResponse {
        private String service;
        private String status;
        private String trxEngine;
        
        public HealthResponse(String service, String status, String trxEngine) {
            this.service = service;
            this.status = status;
            this.trxEngine = trxEngine;
        }
        
        // Getters
        public String getService() { return service; }
        public String getStatus() { return status; }
        public String getTrxEngine() { return trxEngine; }
    }
}