package fr.umontpellier.hai704i.agence.service;

import fr.umontpellier.hai704i.agence.client.ClientHotel;
import fr.umontpellier.hai704i.agence.client.RegistreHotels;
import fr.umontpellier.hai704i.agence.client.dto.OffreHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.OffresHotelDto;
import fr.umontpellier.hai704i.agence.domaine.EchecHotelException;
import fr.umontpellier.hai704i.agence.domaine.IncidentHotel;
import fr.umontpellier.hai704i.agence.domaine.OffreAgence;
import fr.umontpellier.hai704i.agence.domaine.ResultatRechercheOffres;
import fr.umontpellier.hai704i.agence.domaine.TousHotelsIndisponiblesException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OffreAgenceService {

    private final RegistreHotels registreHotels;
    private final String nomAgence;
    private final BigDecimal marge;

    public OffreAgenceService(
            RegistreHotels registreHotels,
            @Value("${agence.nom}") String nomAgence,
            @Value("${agence.marge}") BigDecimal marge
    ) {
        if (marge.signum() < 0) {
            throw new IllegalArgumentException(
                    "La marge de l'agence ne peut pas être négative."
            );
        }

        this.registreHotels = registreHotels;
        this.nomAgence = nomAgence;
        this.marge = marge;
    }

    public ResultatRechercheOffres rechercher(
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

        List<OffreAgence> offres = new ArrayList<>();
        List<IncidentHotel> incidents = new ArrayList<>();
        int hotelsAyantRepondu = 0;

        for (Map.Entry<String, ClientHotel> fournisseur
                : registreHotels.tous().entrySet()) {

            String hotelId = fournisseur.getKey();
            ClientHotel client = fournisseur.getValue();

            try {
                OffresHotelDto reponse = client.rechercher(
                        ville.trim(),
                        dateDebut,
                        dateFin,
                        nbPersonnes
                ).getBody();

                List<OffreAgence> offresHotel = reponse.offres()
                        .stream()
                        .map(offre -> transformer(hotelId, offre))
                        .toList();

                offres.addAll(offresHotel);
                hotelsAyantRepondu++;

            } catch (EchecHotelException exception) {
                incidents.add(new IncidentHotel(
                        hotelId,
                        exception.getNature(),
                        exception.getMessage(),
                        exception.getStatutDistant()
                ));
            }
        }

        if (hotelsAyantRepondu == 0) {
            throw new TousHotelsIndisponiblesException(incidents);
        }

        return new ResultatRechercheOffres(offres, incidents);
    }

    private OffreAgence transformer(
            String hotelId,
            OffreHotelDto offre
    ) {
        BigDecimal prixAgence = offre.prixTotal()
                .multiply(BigDecimal.ONE.add(marge))
                .setScale(2, RoundingMode.HALF_UP);

        String photoUrl = registreHotels.adresse(hotelId)
                .resolve(offre.photoUrl())
                .toString();

        return new OffreAgence(
                hotelId + ":" + offre.id(),
                nomAgence,
                offre.nomHotel(),
                offre.ville(),
                offre.libelleChambre(),
                offre.dateDebut(),
                offre.dateFin(),
                offre.nbPersonnes(),
                prixAgence,
                offre.devise(),
                photoUrl
        );
    }
}