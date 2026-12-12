package fr.umontpellier.hai704i.agence.domaine;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OffreAgence(
        String id,
        String nomAgence,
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