package fr.umontpellier.hai704i.comparateur.domaine;

public class EchecAgenceException extends RuntimeException {

    private final NatureEchecAgence nature;
    private final Integer statutDistant;

    public EchecAgenceException(
            NatureEchecAgence nature,
            String message,
            Integer statutDistant,
            Throwable cause
    ) {
        super(message, cause);
        this.nature = nature;
        this.statutDistant = statutDistant;
    }

    public NatureEchecAgence getNature() {
        return nature;
    }

    public Integer getStatutDistant() {
        return statutDistant;
    }
}