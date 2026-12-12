package fr.umontpellier.hai704i.comparateur.client.dto;

public record IncidentHotelDto(
        String hotelId,
        String nature,
        String detail,
        Integer statutHotel
) {
}