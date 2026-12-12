package fr.umontpellier.hai704i.hotel.domaine;

public record Reservation(
        String id,
        Offre offre,
        String agenceId,
        String nomClient,
        String prenomClient,
        StatutReservation statut,
        long version
) {
}