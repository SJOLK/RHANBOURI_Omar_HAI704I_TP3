package fr.umontpellier.hai704i.agence.domaine;

public class EchecHotelException extends RuntimeException {

    private final NatureEchecHotel nature;
    private final Integer statutDistant;

    public EchecHotelException(
            NatureEchecHotel nature,
            String message,
            Integer statutDistant,
            Throwable cause
    ) {
        super(message, cause);
        this.nature = nature;
        this.statutDistant = statutDistant;
    }

    public NatureEchecHotel getNature() {
        return nature;
    }

    public Integer getStatutDistant() {
        return statutDistant;
    }
}