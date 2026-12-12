package fr.umontpellier.hai704i.agence.api.vue;

import fr.umontpellier.hai704i.agence.domaine.IncidentHotel;
import fr.umontpellier.hai704i.agence.domaine.OffreAgence;

import java.util.List;

public record OffresAgenceVue(
        List<OffreAgence> offres,
        List<IncidentHotel> incidents
) {
}