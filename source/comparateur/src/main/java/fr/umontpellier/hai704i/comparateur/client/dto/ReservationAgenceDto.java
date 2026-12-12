package fr.umontpellier.hai704i.comparateur.client.dto;

import java.math.BigDecimal;

public record ReservationAgenceDto(
        String id,
        String offreId,
        String nomAgence,
        String nomClient,
        String prenomClient,
        BigDecimal prixTotal,
        String devise,
        String statut
) {
}