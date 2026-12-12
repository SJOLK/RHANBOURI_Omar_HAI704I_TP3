package fr.umontpellier.hai704i.hotel.depot.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DemandeIdempotenceJpaRepository
        extends JpaRepository<DemandeIdempotenceEntite, Long> {

    Optional<DemandeIdempotenceEntite>
    findByAgenceIdAndCleIdempotence(
            String agenceId,
            String cleIdempotence
    );
}