package fr.umontpellier.hai704i.agence.domaine;

public class HotelInconnuException extends RuntimeException {

    public HotelInconnuException(String hotelId) {
        super("L'hôtel " + hotelId + " n'est pas référencé par cette agence.");
    }
}