package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.depot.OffreDepot;
import fr.umontpellier.hai704i.hotel.domaine.Offre;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
@Transactional(readOnly = true)
public class OffreDepotJpa implements OffreDepot {

    private final OffreJpaRepository repository;

    public OffreDepotJpa(OffreJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Offre> rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    ) {
        return repository
                .findByVilleIgnoreCaseAndDateDebutAndDateFinAndNbPersonnes(
                        ville,
                        dateDebut,
                        dateFin,
                        nbPersonnes
                )
                .stream()
                .map(OffreEntite::versDomaine)
                .toList();
    }

    @Override
    public Optional<Offre> trouverParId(String id) {
        return repository.findById(id)
                .map(OffreEntite::versDomaine);
    }
}