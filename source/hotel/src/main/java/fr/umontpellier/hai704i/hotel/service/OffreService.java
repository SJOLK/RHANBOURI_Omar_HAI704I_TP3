package fr.umontpellier.hai704i.hotel.service;

import fr.umontpellier.hai704i.hotel.depot.OffreDepot;
import fr.umontpellier.hai704i.hotel.domaine.Offre;
import org.springframework.stereotype.Service;

import fr.umontpellier.hai704i.hotel.depot.ReservationDepot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OffreService {

    private final OffreDepot offreDepot;
    private final ReservationDepot reservationDepot;

    public OffreService(
            OffreDepot offreDepot,
            ReservationDepot reservationDepot
    ) {
        this.offreDepot = offreDepot;
        this.reservationDepot = reservationDepot;
    }

    public List<Offre> rechercher(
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
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        if (nbPersonnes < 1) {
            throw new IllegalArgumentException(
                    "Le nombre de personnes doit être supérieur ou égal à 1."
            );
        }

        return offreDepot
                .rechercher(ville.trim(), dateDebut, dateFin, nbPersonnes)
                .stream()
                .filter(offre -> !reservationDepot.estOffreReservee(offre.id()))
                .toList();
    }

    public Optional<Offre> trouverParId(String id) {
        return offreDepot.trouverParId(id);
    }
}