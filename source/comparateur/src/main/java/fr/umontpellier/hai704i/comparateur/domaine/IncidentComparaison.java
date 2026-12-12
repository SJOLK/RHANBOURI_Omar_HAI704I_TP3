package fr.umontpellier.hai704i.comparateur.domaine;

public record IncidentComparaison(
        String agenceId,
        String hotelId,
        String nature,
        String detail,
        Integer statutDistant
) {
}