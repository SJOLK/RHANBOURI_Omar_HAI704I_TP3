package fr.umontpellier.hai704i.hotel.depot;

import fr.umontpellier.hai704i.hotel.domaine.Offre;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OffreDepot {

    List<Offre> rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    );

    Optional<Offre> trouverParId(String id);
}