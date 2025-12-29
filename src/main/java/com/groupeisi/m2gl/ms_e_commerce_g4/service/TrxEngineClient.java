package com.groupeisi.m2gl.ms_e_commerce_g4.service;

import com.groupeisi.m2gl.ms_e_commerce_g4.dto.TransfertDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrxEngineClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${trx-engine.base-url}")
    private String trxEngineBaseUrl;
    
    /**
     * Récupère les informations d'un compte par téléphone
     */
    public Map<String, Object> getCompteByPhone(String telephone) {
        String url = trxEngineBaseUrl + "/api/compte/by-phone/" + telephone;
        log.info("📞 Appel Trx-engine: GET {}", url);
        
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            log.info("📥 Réponse Trx-engine: {}", response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            } else {
                log.error("❌ Réponse invalide de Trx-engine");
                throw new RuntimeException("Service Trx-engine indisponible");
            }
        } catch (Exception e) {
            log.error("💥 Erreur lors de l'appel à Trx-engine: {}", e.getMessage());
            throw new RuntimeException("Service Trx-engine indisponible: " + e.getMessage());
        }
    }
    
    /**
     * Effectue un transfert entre deux comptes
     */
    public Map<String, Object> effectuerTransfert(TransfertDto transfertDto) {
        String url = trxEngineBaseUrl + "/api/transferts";
        log.info("💸 Appel Trx-engine: POST {} - Transfert: {}", url, transfertDto);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<TransfertDto> request = new HttpEntity<>(transfertDto, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            
            log.info("📥 Réponse transfert Trx-engine: {}", response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            } else {
                log.error("❌ Échec du transfert Trx-engine");
                throw new RuntimeException("Échec du transfert");
            }
        } catch (Exception e) {
            log.error("💥 Erreur lors du transfert Trx-engine: {}", e.getMessage());
            throw new RuntimeException("Échec du transfert: " + e.getMessage());
        }
    }
    
    /**
     * Extrait l'UUID du compte depuis la réponse de Trx-engine
     */
    public String extractCompteUuid(Map<String, Object> compteResponse) {
        if (compteResponse != null && 
            compteResponse.containsKey("data") && 
            compteResponse.get("data") instanceof Map) {
            
            Map<String, Object> data = (Map<String, Object>) compteResponse.get("data");
            if (data.containsKey("numCompte")) {
                return (String) data.get("numCompte");
            }
        }
        throw new RuntimeException("Impossible d'extraire l'UUID du compte");
    }
    
    /**
     * Vérifie si un compte est valide (ENABLE)
     */
    public boolean isCompteValide(Map<String, Object> compteResponse) {
        if (compteResponse != null && 
            compteResponse.containsKey("success") && 
            Boolean.TRUE.equals(compteResponse.get("success"))) {
            
            if (compteResponse.containsKey("data") && 
                compteResponse.get("data") instanceof Map) {
                
                Map<String, Object> data = (Map<String, Object>) compteResponse.get("data");
                return "ENABLE".equals(data.get("status"));
            }
        }
        return false;
    }
}