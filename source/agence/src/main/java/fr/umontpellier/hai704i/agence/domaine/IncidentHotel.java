package fr.umontpellier.hai704i.agence.domaine;

public record IncidentHotel(
        String hotelId,
        NatureEchecHotel nature,
        String detail,
        Integer statutHotel
) {
}