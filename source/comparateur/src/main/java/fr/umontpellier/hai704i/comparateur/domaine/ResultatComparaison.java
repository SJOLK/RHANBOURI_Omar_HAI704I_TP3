package fr.umontpellier.hai704i.comparateur.domaine;

import java.util.List;

public record ResultatComparaison(
        List<OffreComparee> offres,
        List<IncidentComparaison> incidents,
        int agencesAyantRepondu
) {
    public ResultatComparaison {
        offres = List.copyOf(offres);
        incidents = List.copyOf(incidents);
    }
}