package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.domaine.StatutReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReservationJpaRepository
        extends JpaRepository<ReservationEntite, String> {

    boolean existsByOffre_IdAndStatut(
            String offreId,
            StatutReservation statut
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select r
            from ReservationEntite r
            where r.id = :id
            """)
    Optional<ReservationEntite> trouverPourModification(
            @Param("id") String id
    );
}