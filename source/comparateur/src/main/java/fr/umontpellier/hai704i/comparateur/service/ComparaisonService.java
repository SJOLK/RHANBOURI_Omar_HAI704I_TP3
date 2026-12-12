package fr.umontpellier.hai704i.comparateur.service;

import fr.umontpellier.hai704i.comparateur.client.ClientAgence;
import fr.umontpellier.hai704i.comparateur.client.RegistreAgences;
import fr.umontpellier.hai704i.comparateur.client.dto.IncidentHotelDto;
import fr.umontpellier.hai704i.comparateur.client.dto.OffreAgenceDto;
import fr.umontpellier.hai704i.comparateur.client.dto.OffresAgenceDto;
import fr.umontpellier.hai704i.comparateur.domaine.EchecAgenceException;
import fr.umontpellier.hai704i.comparateur.domaine.IncidentComparaison;
import fr.umontpellier.hai704i.comparateur.domaine.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatComparaison;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class ComparaisonService {

    private final RegistreAgences registreAgences;

    public ComparaisonService(RegistreAgences registreAgences) {
        this.registreAgences = registreAgences;
    }

    public ResultatComparaison rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    ) {
        if (ville == null || ville.isBlank()) {
            throw new IllegalArgumentException(
                    "La ville est obligatoire."
            );
        }

        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                    "Les dates du séjour sont obligatoires."
            );
        }

        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        if (nbPersonnes < 1) {
            throw new IllegalArgumentException(
                    "Le nombre de personnes doit être supérieur à zéro."
            );
        }

        List<OffreComparee> offres = new ArrayList<>();
        List<IncidentComparaison> incidents = new ArrayList<>();
        int agencesAyantRepondu = 0;

        for (Map.Entry<String, ClientAgence> fournisseur
                : registreAgences.tous().entrySet()) {

            String agenceId = fournisseur.getKey();
            ClientAgence client = fournisseur.getValue();

            try {
                OffresAgenceDto resultat = client.rechercher(
                        ville.trim(),
                        dateDebut,
                        dateFin,
                        nbPersonnes
                );

                for (OffreAgenceDto offre : resultat.offres()) {
                    offres.add(new OffreComparee(agenceId, offre));
                }

                for (IncidentHotelDto incident : resultat.incidents()) {
                    incidents.add(new IncidentComparaison(
                            agenceId,
                            incident.hotelId(),
                            incident.nature(),
                            incident.detail(),
                            incident.statutHotel()
                    ));
                }

                agencesAyantRepondu++;

            } catch (EchecAgenceException exception) {
                incidents.add(new IncidentComparaison(
                        agenceId,
                        null,
                        exception.getNature().name(),
                        exception.getMessage(),
                        exception.getStatutDistant()
                ));
            }
        }

        offres.sort(
                Comparator.comparing(
                                (OffreComparee offre) -> offre.offre().prixTotal()
                        )
                        .thenComparing(OffreComparee::agenceId)
                        .thenComparing(offre -> offre.offre().id())
        );

        return new ResultatComparaison(
                offres,
                incidents,
                agencesAyantRepondu
        );
    }
}