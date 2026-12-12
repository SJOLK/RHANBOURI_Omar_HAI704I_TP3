package fr.umontpellier.hai704i.agence.domaine;

import java.util.List;

public record ResultatRechercheOffres(
        List<OffreAgence> offres,
        List<IncidentHotel> incidents
) {
    public ResultatRechercheOffres {
        offres = List.copyOf(offres);
        incidents = List.copyOf(incidents);
    }
}