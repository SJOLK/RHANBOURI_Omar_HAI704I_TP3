package fr.umontpellier.hai704i.hotel.domaine;

public class OffreIndisponibleException extends RuntimeException {

    public OffreIndisponibleException(String offreId) {
        super(
                "L'offre " + offreId
                        + " n'est plus disponible pour ce séjour."
        );
    }
}