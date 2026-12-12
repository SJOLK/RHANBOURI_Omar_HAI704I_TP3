package fr.umontpellier.hai704i.agence.domaine;

import java.util.List;

public class TousHotelsIndisponiblesException extends RuntimeException {

    private final List<IncidentHotel> incidents;

    public TousHotelsIndisponiblesException(
            List<IncidentHotel> incidents
    ) {
        super("Aucun hôtel n'a pu fournir une réponse de recherche.");

        this.incidents = List.copyOf(incidents);
    }

    public List<IncidentHotel> getIncidents() {
        return incidents;
    }
}