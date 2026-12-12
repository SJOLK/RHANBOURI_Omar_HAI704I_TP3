package fr.umontpellier.hai704i.comparateur.client.dto;

import java.util.List;

public record OffresAgenceDto(
        List<OffreAgenceDto> offres,
        List<IncidentHotelDto> incidents
) {
}