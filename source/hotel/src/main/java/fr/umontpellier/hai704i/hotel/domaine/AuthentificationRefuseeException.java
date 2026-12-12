package fr.umontpellier.hai704i.hotel.domaine;

public class AuthentificationRefuseeException extends RuntimeException {

    public AuthentificationRefuseeException() {
        super("Les identifiants de l'agence sont absents ou incorrects.");
    }
}