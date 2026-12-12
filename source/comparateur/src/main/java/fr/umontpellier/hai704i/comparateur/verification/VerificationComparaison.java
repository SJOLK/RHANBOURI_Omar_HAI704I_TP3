package fr.umontpellier.hai704i.comparateur.verification;

import fr.umontpellier.hai704i.comparateur.domaine.IncidentComparaison;
import fr.umontpellier.hai704i.comparateur.domaine.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.service.ComparaisonService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("verification-comparaison")
public class VerificationComparaison implements CommandLineRunner {

    private final ComparaisonService comparaisonService;

    public VerificationComparaison(
            ComparaisonService comparaisonService
    ) {
        this.comparaisonService = comparaisonService;
    }

    @Override
    public void run(String... args) {
        ResultatComparaison resultat = comparaisonService.rechercher(
                "Montpellier",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 12),
                2
        );

        System.out.println(
                "Agences ayant répondu : "
                        + resultat.agencesAyantRepondu()
        );

        if (resultat.agencesAyantRepondu() == 0) {
            System.out.println("La recherche a échoué auprès de toutes les agences.");
        } else if (resultat.offres().isEmpty()) {
            System.out.println("Aucune offre ne correspond à la recherche.");
        }

        int numero = 1;

        for (OffreComparee proposition : resultat.offres()) {
            System.out.println(
                    numero++ + " | "
                            + proposition.agenceId() + " | "
                            + proposition.offre().nomAgence() + " | "
                            + proposition.offre().id() + " | "
                            + proposition.offre().prixTotal() + " "
                            + proposition.offre().devise()
            );
        }

        for (IncidentComparaison incident : resultat.incidents()) {
            System.out.println(
                    "Incident | agence=" + incident.agenceId()
                            + " | hôtel=" + incident.hotelId()
                            + " | " + incident.nature()
                            + " | " + incident.detail()
            );
        }
    }
}