package com.groupeisi.m2gl.ms_e_commerce_g4.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class TransfertDto {
    private UUID compteEmetteur;    // UUID du client
    private UUID compteRecepteur;   // UUID du marchand
    private Float montant;
}