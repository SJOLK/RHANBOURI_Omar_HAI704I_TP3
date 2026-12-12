package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.domaine.Offre;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("jpa")
public class InitialisationOffresJpa implements ApplicationRunner {

    private final OffreJpaRepository repository;

    public InitialisationOffresJpa(OffreJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Offre> offres = List.of(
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

        for (Offre offre : offres) {
            if (!repository.existsById(offre.id())) {
                repository.save(OffreEntite.depuis(offre));
            }
        }
    }
}
