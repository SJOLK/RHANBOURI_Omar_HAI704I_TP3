package fr.umontpellier.hai704i.hotel.domaine;

public class AccesReservationRefuseException extends RuntimeException {

    public AccesReservationRefuseException() {
        super("Cette réservation appartient à une autre agence.");
    }
}