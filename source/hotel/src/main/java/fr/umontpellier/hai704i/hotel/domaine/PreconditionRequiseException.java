package fr.umontpellier.hai704i.hotel.domaine;

public class PreconditionRequiseException extends RuntimeException {

    public PreconditionRequiseException() {
        super("L'en-tête If-Match est obligatoire pour modifier une réservation.");
    }
}