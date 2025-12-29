package com.groupeisi.m2gl.ms_e_commerce_g4.controller;

import com.groupeisi.m2gl.ms_e_commerce_g4.dto.PaiementRequest;
import com.groupeisi.m2gl.ms_e_commerce_g4.dto.PaiementResponse;
import com.groupeisi.m2gl.ms_e_commerce_g4.service.PaiementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class PaiementGraphQLController {
    
    private static final Logger log = LoggerFactory.getLogger(PaiementGraphQLController.class);
    
    private final PaiementService paiementService;
    
    public PaiementGraphQLController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }
    
    @MutationMapping
    public PaiementResponse effectuerPaiement(@Argument PaiementInput input) {
        log.info("📥 Mutation GraphQL reçue: {} → {} ({} FCFA)", 
                 input.telephoneClient(),
                 input.telephoneMarchand() != null ? input.telephoneMarchand() : "UUID:" + input.compteMarchandUuid(),
                 input.montant());
        
        PaiementRequest request = new PaiementRequest();
        request.setTelephoneClient(input.telephoneClient());
        request.setTelephoneMarchand(input.telephoneMarchand());
        request.setCompteMarchandUuid(input.compteMarchandUuid());
        request.setMontant(input.montant());
        request.setReferenceCommande(input.referenceCommande());
        request.setDescription(input.description());
        
        return paiementService.effectuerPaiement(request);
    }
    
    @QueryMapping
    public HealthResponse healthCheck() {
        boolean trxEngineAvailable = paiementService.isTrxEngineAvailable();
        
        return new HealthResponse(
            "Ecommerce GraphQL Service",
            "UP",
            trxEngineAvailable ? "CONNECTED" : "DISCONNECTED"
        );
    }
    
    // Record pour l'input GraphQL
    public record PaiementInput(
        String telephoneClient,
        String telephoneMarchand,
        String compteMarchandUuid,
        Float montant,
        String referenceCommande,
        String description
    ) {}
    
    // Record pour la réponse health
    public record HealthResponse(
        String service,
        String status,
        String trxEngine
    ) {}
}