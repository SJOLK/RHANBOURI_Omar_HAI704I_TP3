package fr.umontpellier.hai704i.comparateur.console;

import fr.umontpellier.hai704i.comparateur.domaine.*;
import fr.umontpellier.hai704i.comparateur.service.ComparaisonService;
import fr.umontpellier.hai704i.comparateur.service.ReservationComparateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

@Component
@Profile("cli")
public class ConsoleComparateur implements CommandLineRunner {

    private final ComparaisonService comparaisonService;
    private final ReservationComparateurService reservationService;

    private DemandeReservationComparateur derniereDemande;
    private ResultatReservationComparateur reservationConsultee;

    public ConsoleComparateur(
            ComparaisonService comparaisonService,
            ReservationComparateurService reservationService
    ) {
        this.comparaisonService = comparaisonService;
        this.reservationService = reservationService;
    }

    @Override
    public void run(String... args) {
        Scanner clavier = new Scanner(System.in);

        try {
            boolean continuer = true;

            while (continuer) {
                System.out.println();
                System.out.println("=== Comparateur de sejours ===");
                System.out.println("1. Rechercher et reserver");
                System.out.println("2. Rejouer la derniere demande");
                System.out.println("3. Consulter une reservation");
                System.out.println("4. Modifier la reservation consultee");
                System.out.println("5. Annuler la reservation consultee");
                System.out.println("0. Quitter");

                String choix = lire(clavier, "Votre choix : ");

                try {
                    switch (choix) {
                        case "1" -> rechercherEtReserver(clavier);
                        case "2" -> rejouer();
                        case "3" -> consulter(clavier);
                        case "4" -> modifier(clavier);
                        case "5" -> annuler(clavier);
                        case "0" -> continuer = false;
                        default -> System.out.println("Choix inconnu.");
                    }
                } catch (EchecAgenceException exception) {
                    System.out.println(
                            "Incident agence : " + exception.getNature()
                    );
                    System.out.println(exception.getMessage());
                    System.out.println(
                            "Pour une creation incertaine, utilisez l'option 2. "
                                    + "Pour verifier une reservation, utilisez l'option 3."
                    );
                } catch (IllegalArgumentException exception) {
                    System.out.println(
                            "Saisie invalide : " + exception.getMessage()
                    );
                }
            }
        } catch (FinSaisieException exception) {
            System.out.println();
            System.out.println("Fin de la saisie.");
        }

        System.out.println("Au revoir.");
    }

    private void rechercherEtReserver(Scanner clavier) {
        String ville = lire(clavier, "Ville : ");

        if (ville.isBlank()) {
            throw new IllegalArgumentException(
                    "La ville est obligatoire."
            );
        }

        LocalDate debut = lireDate(clavier, "Date de debut (AAAA-MM-JJ) : ");
        LocalDate fin = lireDate(clavier, "Date de fin (AAAA-MM-JJ) : ");

        if (!fin.isAfter(debut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit suivre la date de debut."
            );
        }

        int personnes = lireEntier(clavier, "Nombre de personnes : ");

        if (personnes <= 0) {
            throw new IllegalArgumentException(
                    "Le nombre de personnes doit etre positif."
            );
        }

        ResultatComparaison resultat = comparaisonService.rechercher(
                ville,
                debut,
                fin,
                personnes
        );

        for (IncidentComparaison incident : resultat.incidents()) {
            String fournisseur = incident.hotelId() == null
                    ? incident.agenceId()
                    : incident.agenceId() + " / " + incident.hotelId();

            System.out.println(
                    "Incident " + fournisseur + " : " + incident.detail()
            );
        }

        if (resultat.agencesAyantRepondu() == 0) {
            System.out.println("Aucune agence n'a pu repondre.");
            return;
        }

        if (resultat.offres().isEmpty()) {
            System.out.println("Aucune offre disponible.");
            return;
        }

        for (int i = 0; i < resultat.offres().size(); i++) {
            OffreComparee proposition = resultat.offres().get(i);

            System.out.println(
                    (i + 1) + " | "
                            + proposition.offre().nomAgence() + " | "
                            + proposition.offre().id() + " | "
                            + proposition.offre().prixTotal() + " "
                            + proposition.offre().devise()
            );
        }

        int numero = lireEntier(
                clavier,
                "Numero de l'offre (0 pour revenir au menu) : "
        );

        if (numero == 0) {
            return;
        }

        if (numero < 1 || numero > resultat.offres().size()) {
            throw new IllegalArgumentException(
                    "Ce numero d'offre n'existe pas."
            );
        }

        OffreComparee selection = resultat.offres().get(numero - 1);

        String nom = lire(clavier, "Nom : ");
        String prenom = lire(clavier, "Prenom : ");

        // Preparation avant confirmation, sans appel de reservation.
        DemandeReservationComparateur demande =
                reservationService.preparer(selection, nom, prenom);

        String confirmation = lire(
                clavier,
                "Confirmer la reservation pour "
                        + selection.offre().prixTotal() + " "
                        + selection.offre().devise()
                        + " ? (oui/non) : "
        );

        if (!confirmation.equalsIgnoreCase("oui")) {
            System.out.println("Demande abandonnee.");
            return;
        }

        // Conserver la demande avant l'envoi :
        // une panne peut survenir apres sa reception par l'agence.
        derniereDemande = demande;

        afficherReservation(reservationService.envoyer(derniereDemande));
    }

    private void rejouer() {
        if (derniereDemande == null) {
            System.out.println("Aucune demande a rejouer.");
            return;
        }

        // La meme demande conserve exactement la meme cle.
        afficherReservation(reservationService.envoyer(derniereDemande));
    }

    private void afficherReservation(
            ResultatReservationComparateur resultat
    ) {
        System.out.println(
                resultat.nouvelleCreation()
                        ? "Reservation creee."
                        : "Reservation existante retrouvee."
        );
        System.out.println("Agence : " + resultat.agenceId());
        System.out.println("Reference : " + resultat.reservation().id());
        System.out.println(
                "Prix : " + resultat.reservation().prixTotal()
                        + " " + resultat.reservation().devise()
        );
    }

    private String lire(Scanner clavier, String invite) {
        System.out.print(invite);

        if (!clavier.hasNextLine()) {
            throw new FinSaisieException();
        }

        return clavier.nextLine().trim();
    }

    private int lireEntier(Scanner clavier, String invite) {
        try {
            return Integer.parseInt(lire(clavier, invite));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Un nombre entier est attendu."
            );
        }
    }

    private LocalDate lireDate(Scanner clavier, String invite) {
        try {
            return LocalDate.parse(lire(clavier, invite));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "La date doit respecter le format AAAA-MM-JJ."
            );
        }
    }

    private void consulter(Scanner clavier) {
        String agenceId = lire(
                clavier,
                "Identifiant de l'agence (exemple A2) : "
        );

        String reference = lire(
                clavier,
                "Reference de reservation (exemple H1:...) : "
        );

        // Une consultation echouee ne doit pas laisser une ancienne
        // reservation selectionnee par erreur.
        reservationConsultee = null;

        reservationConsultee = reservationService.consulter(
                agenceId,
                reference
        );

        afficherDetailsReservation();
    }

    private void modifier(Scanner clavier) {
        if (reservationConsultee == null) {
            System.out.println(
                    "Consultez d'abord une reservation avec l'option 3."
            );
            return;
        }

        String nom = lire(clavier, "Nouveau nom : ");
        String prenom = lire(clavier, "Nouveau prenom : ");

        String confirmation = lire(
                clavier,
                "Confirmer la modification ? (oui/non) : "
        );

        if (!confirmation.equalsIgnoreCase("oui")) {
            System.out.println("Modification abandonnee.");
            return;
        }

        try {
            reservationConsultee = reservationService.modifier(
                    reservationConsultee.agenceId(),
                    reservationConsultee.reservation().id(),
                    reservationConsultee.etag(),
                    nom,
                    prenom
            );
        } catch (EchecAgenceException exception) {
            // L'etat peut avoir change : imposer une nouvelle lecture.
            reservationConsultee = null;

            System.out.println(
                    "La modification n'a pas pu etre confirmee. "
                            + "Consultez de nouveau la reservation."
            );

            throw exception;
        }

        System.out.println("Modification effectuee.");
        afficherDetailsReservation();
    }

    private void annuler(Scanner clavier) {
        if (reservationConsultee == null) {
            System.out.println(
                    "Consultez d'abord une reservation avec l'option 3."
            );
            return;
        }

        String confirmation = lire(
                clavier,
                "Annuler la reservation "
                        + reservationConsultee.reservation().id()
                        + " ? (oui/non) : "
        );

        if (!confirmation.equalsIgnoreCase("oui")) {
            System.out.println("Demande d'annulation abandonnee.");
            return;
        }

        String agenceId = reservationConsultee.agenceId();
        String reference = reservationConsultee.reservation().id();

        // Apres l'appel, l'ancien etat ne doit plus etre reutilise.
        reservationConsultee = null;

        reservationService.annuler(agenceId, reference);

        System.out.println("Annulation effectuee.");

        reservationConsultee = reservationService.consulter(
                agenceId,
                reference
        );

        afficherDetailsReservation();
    }

    private void afficherDetailsReservation() {
        var reservation = reservationConsultee.reservation();

        System.out.println("Agence : " + reservationConsultee.agenceId());
        System.out.println("Reference : " + reservation.id());
        System.out.println(
                "Client : " + reservation.nomClient()
                        + " " + reservation.prenomClient()
        );
        System.out.println(
                "Prix : " + reservation.prixTotal()
                        + " " + reservation.devise()
        );
        System.out.println("Statut : " + reservation.statut());
    }

    private static class FinSaisieException extends RuntimeException {
    }
}