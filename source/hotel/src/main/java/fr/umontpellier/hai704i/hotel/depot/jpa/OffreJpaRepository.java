package fr.umontpellier.hai704i.hotel.depot.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface OffreJpaRepository
        extends JpaRepository<OffreEntite, String> {

    List<OffreEntite>
    findByVilleIgnoreCaseAndDateDebutAndDateFinAndNbPersonnes(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OffreEntite o order by o.id")
    List<OffreEntite> verrouillerPourReservation();
}