package fr.umontpellier.hai704i.hotel.domaine;

public record ResultatCreationReservation(
        Reservation reservation,
        boolean nouvelleCreation
) {
}