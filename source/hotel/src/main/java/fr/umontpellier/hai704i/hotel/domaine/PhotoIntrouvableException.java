package fr.umontpellier.hai704i.hotel.domaine;

public class PhotoIntrouvableException extends RuntimeException {

    public PhotoIntrouvableException(String offreId) {
        super("La photo de l'offre " + offreId + " est introuvable.");
    }
}