package fr.umontpellier.hai704i.agence.domaine;

public record ResultatReservationAgence(
        ReservationAgence reservation,
        boolean nouvelleCreation,
        String etag
) {
}