package fr.umontpellier.hai704i.hotel.api.vue;

import fr.umontpellier.hai704i.hotel.domaine.Offre;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OffreVue(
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

    public static OffreVue depuis(Offre offre) {
        return new OffreVue(
                offre.id(),
                offre.nomHotel(),
                offre.ville(),
                offre.libelleChambre(),
                offre.dateDebut(),
                offre.dateFin(),
                offre.nbPersonnes(),
                offre.prixTotal(),
                "EUR",
                "/api/v1/offres/" + offre.id() + "/photo"
        );
    }
}