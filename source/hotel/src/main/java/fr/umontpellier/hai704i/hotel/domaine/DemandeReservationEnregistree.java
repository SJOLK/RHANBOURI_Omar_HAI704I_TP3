package fr.umontpellier.hai704i.hotel.domaine;

public record DemandeReservationEnregistree(
        DemandeReservation demande,
        String reservationId
) {
}