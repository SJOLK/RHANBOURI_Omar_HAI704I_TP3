package fr.umontpellier.hai704i.agence.client.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OffreHotelDto(
        String id,
        String nomHotel,
        String ville,
        String libelleChambre,
        LocalDate dateDebut,
        LocalDate dateFin,
        int nbPersonnes,
        BigDecimal prixTotal,
        String devise,
        String photoUrl
) {
}