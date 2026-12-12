package fr.umontpellier.hai704i.hotel.domaine;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Offre(
        String id,
        String nomHotel,
        String ville,
        String libelleChambre,
        LocalDate dateDebut,
        LocalDate dateFin,
        int nbPersonnes,
        BigDecimal prixTotal,
        String photoNom
) {
}