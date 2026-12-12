package fr.umontpellier.hai704i.hotel.domaine;

public class OffreIntrouvableException extends RuntimeException {

    public OffreIntrouvableException(String id) {
        super("L'offre " + id + " n'existe pas.");
    }
}