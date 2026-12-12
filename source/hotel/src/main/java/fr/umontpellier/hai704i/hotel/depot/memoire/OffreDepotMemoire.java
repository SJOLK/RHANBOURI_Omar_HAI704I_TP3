package fr.umontpellier.hai704i.hotel.depot.memoire;

import fr.umontpellier.hai704i.hotel.depot.OffreDepot;
import fr.umontpellier.hai704i.hotel.domaine.Offre;
import org.springframework.stereotype.Repository;

import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!jpa")
public class OffreDepotMemoire implements OffreDepot {

    private final List<Offre> offres = List.of(
            new Offre(
                    "O1",
                    "Hotel Centre",
                    "Montpellier",
                    "Chambre double",
                    LocalDate.of(2027, 1, 6),
                    LocalDate.of(2027, 1, 8),
                    2,
                    new BigDecimal("200.00"),
                    "images/chambre-double.jpg"
            ),
            new Offre(
                    "O2",
                    "Hotel Centre",
                    "Montpellier",
                    "Chambre familiale",
                    LocalDate.of(2027, 1, 6),
                    LocalDate.of(2027, 1, 8),
                    4,
                    new BigDecimal("300.00"),
                    "images/chambre-familiale.jpg"
            ),
            new Offre(
                    "O3",
                    "Hotel Centre",
                    "Montpellier",
                    "Chambre double",
                    LocalDate.of(2027, 1, 10),
                    LocalDate.of(2027, 1, 12),
                    2,
                    new BigDecimal("220.00"),
                    "images/chambre-double.jpg"
            )
    );

    @Override
    public List<Offre> rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    ) {
        return offres.stream()
                .filter(offre -> offre.ville().equalsIgnoreCase(ville))
                .filter(offre -> offre.dateDebut().equals(dateDebut))
                .filter(offre -> offre.dateFin().equals(dateFin))
                .filter(offre -> offre.nbPersonnes() == nbPersonnes)
                .toList();
    }

    @Override
    public Optional<Offre> trouverParId(String id) {
        return offres.stream()
                .filter(offre -> offre.id().equals(id))
                .findFirst();
    }
}