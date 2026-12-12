package fr.umontpellier.hai704i.hotel.domaine;

public class ReservationIntrouvableException extends RuntimeException {

    public ReservationIntrouvableException(String id) {
        super("La réservation " + id + " n'existe pas.");
    }
}