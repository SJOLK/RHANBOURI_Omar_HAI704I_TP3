package fr.umontpellier.hai704i.comparateur.verification;

import fr.umontpellier.hai704i.comparateur.domaine.DemandeReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domaine.EchecAgenceException;
import fr.umontpellier.hai704i.comparateur.domaine.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatReservationComparateur;
import fr.umontpellier.hai704i.comparateur.service.ComparaisonService;
import fr.umontpellier.hai704i.comparateur.service.ReservationComparateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("verification-reservation")
public class VerificationReservationComparateur implements CommandLineRunner {

    private final ComparaisonService comparaisonService;
    private final ReservationComparateurService reservationService;

    public VerificationReservationComparateur(
            ComparaisonService comparaisonService,
            ReservationComparateurService reservationService
    ) {
        this.comparaisonService = comparaisonService;
        this.reservationService = reservationService;
    }

    @Override
    public void run(String... args) {
        ResultatComparaison comparaison = comparaisonService.rechercher(
                "Montpellier",
                LocalDate.of(2027, 1, 6),
                LocalDate.of(2027, 1, 8),
                2
        );

        if (comparaison.agencesAyantRepondu() == 0) {
            System.out.println("Aucune agence n'a pu répondre.");
            return;
        }

        if (comparaison.offres().isEmpty()) {
            System.out.println("Aucune offre disponible.");
            return;
        }

        OffreComparee choix = comparaison.offres().getFirst();

        System.out.println(
                "Offre sélectionnée : "
                        + choix.agenceId()
                        + " | " + choix.offre().id()
                        + " | " + choix.offre().prixTotal()
                        + " " + choix.offre().devise()
        );

        DemandeReservationComparateur demande =
                reservationService.preparer(
                        choix,
                        "Rhanbouri",
                        "Omar"
                );

        System.out.println(
                "Clé d'idempotence : " + demande.cleIdempotence()
        );

        try {
            ResultatReservationComparateur creation =
                    reservationService.envoyer(demande);

            afficher("Premier envoi", creation);

            ResultatReservationComparateur consultation =
                    reservationService.consulter(
                            demande.agenceId(),
                            creation.reservation().id()
                    );

            afficher("Consultation", consultation);

            if (!creation.reservation().id()
                    .equals(consultation.reservation().id())
                    || creation.reservation().prixTotal()
                    .compareTo(consultation.reservation().prixTotal()) != 0
                    || !java.util.Objects.equals(
                    creation.reservation().devise(),
                    consultation.reservation().devise()
            )
                    || !java.util.Objects.equals(
                    creation.etag(),
                    consultation.etag()
            )) {
                throw new IllegalStateException(
                        "Test échoué : la réservation consultée diffère de la création."
                );
            }

            System.out.println("Consultation validée : id, prix, devise et ETag identiques.");

            ResultatReservationComparateur rejeu =
                    reservationService.envoyer(demande);

            afficher("Rejeu", rejeu);

            System.out.println(
                    "Même réservation : "
                            + creation.reservation().id()
                            .equals(rejeu.reservation().id())
            );


            DemandeReservationComparateur demandeModifiee =
                    new DemandeReservationComparateur(
                            demande.agenceId(),
                            demande.cleIdempotence(),
                            demande.offreId(),
                            "AutreNom",
                            demande.prenomClient()
                    );

            try {
                reservationService.envoyer(demandeModifiee);

                throw new IllegalStateException(
                        "Test échoué : la même clé avec un contenu différent a été acceptée."
                );
            } catch (EchecAgenceException conflit) {
                if (!Integer.valueOf(409).equals(conflit.getStatutDistant())) {
                    throw new IllegalStateException(
                            "Test échoué : statut 409 attendu, reçu : "
                                    + conflit.getStatutDistant(),
                            conflit
                    );
                }

                System.out.println(
                        "Conflit validé : même clé + nom différent → statut=409"
                );
            }
        } catch (EchecAgenceException exception) {
            System.out.println(
                    "Incident agence : " + exception.getNature()
            );
            System.out.println(exception.getMessage());

            if (exception.getStatutDistant() != null) {
                System.out.println(
                        "Statut agence : " + exception.getStatutDistant()
                );
            }
        }
    }

    private void afficher(
            String libelle,
            ResultatReservationComparateur resultat
    ) {
        System.out.println(
                libelle
                        + " | statut="
                        + (resultat.nouvelleCreation() ? 201 : 200)
                        + " | id=" + resultat.reservation().id()
                        + " | prix=" + resultat.reservation().prixTotal()
                        + " " + resultat.reservation().devise()
                        + " | ETag=" + resultat.etag()
        );
    }
}