package fr.umontpellier.hai704i.hotel.domaine;

public class VersionReservationDepasseeException extends RuntimeException {

    public VersionReservationDepasseeException() {
        super("La réservation a été modifiée. Consultez sa nouvelle version.");
    }
}