package fr.umontpellier.hai704i.agence.client.dto;

import java.math.BigDecimal;

public record ReservationHotelDto(
        String id,
        String offreId,
        String nomClient,
        String prenomClient,
        BigDecimal prixTotal,
        String devise,
        String statut
) {
}