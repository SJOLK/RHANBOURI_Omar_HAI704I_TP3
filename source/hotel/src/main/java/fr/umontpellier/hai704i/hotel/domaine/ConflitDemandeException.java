package fr.umontpellier.hai704i.hotel.domaine;

public class ConflitDemandeException extends RuntimeException {

    public ConflitDemandeException() {
        super(
                "Cette clé d'idempotence a déjà été utilisée "
                        + "pour une demande différente."
        );
    }
}