package fr.umontpellier.hai704i.agence.client.dto;

import java.util.List;

public record OffresHotelDto(
        List<OffreHotelDto> offres
) {
}