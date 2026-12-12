package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.depot.ReservationDepot;
import fr.umontpellier.hai704i.hotel.domaine.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Profile("jpa")
@Transactional
public class ReservationDepotJpa implements ReservationDepot {

    private final OffreJpaRepository offres;
    private final ReservationJpaRepository reservations;
    private final DemandeIdempotenceJpaRepository demandes;

    public ReservationDepotJpa(
            OffreJpaRepository offres,
            ReservationJpaRepository reservations,
            DemandeIdempotenceJpaRepository demandes
    ) {
        this.offres = offres;
        this.reservations = reservations;
        this.demandes = demandes;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> trouverParId(String id) {
        return reservations.findById(id)
                .map(ReservationEntite::versDomaine);
    }

    @Override
    public ResultatCreationReservation creerOuRetrouver(
            Reservation proposition,
            DemandeReservation demande
    ) {
        // Verrou commun pris avant de rechercher la clé d'idempotence.
        var catalogue = offres.verrouillerPourReservation();

        var existante = demandes.findByAgenceIdAndCleIdempotence(
                demande.agenceId(),
                demande.cleIdempotence()
        );

        if (existante.isPresent()) {
            DemandeIdempotenceEntite enregistree = existante.get();

            if (!enregistree.versDemande().equals(demande)) {
                throw new ConflitDemandeException();
            }

            return new ResultatCreationReservation(
                    enregistree.getReservation().versDomaine(),
                    false
            );
        }

        OffreEntite offre = catalogue.stream()
                .filter(entite -> entite.versDomaine().id()
                        .equals(demande.offreId()))
                .findFirst()
                .orElseThrow(
                        () -> new OffreIntrouvableException(
                                demande.offreId()
                        )
                );

        if (estOffreReservee(demande.offreId())) {
            throw new OffreIndisponibleException(demande.offreId());
        }

        if (reservations.existsById(proposition.id())) {
            throw new IllegalStateException(
                    "L'identifiant de réservation existe déjà."
            );
        }

        ReservationEntite reservation = reservations.save(
                ReservationEntite.depuis(proposition, offre)
        );

        demandes.save(
                DemandeIdempotenceEntite.depuis(demande, reservation)
        );

        return new ResultatCreationReservation(
                reservation.versDomaine(),
                true
        );
    }

    @Override
    public Reservation modifierClient(
            String reservationId,
            String agenceId,
            String ifMatch,
            String nomClient,
            String prenomClient
    ) {
        ReservationEntite entite =
                trouverEtVerrouiller(reservationId, agenceId);

        Reservation actuelle = entite.versDomaine();
        String etagActuel = "\"" + actuelle.version() + "\"";

        if (!etagActuel.equals(ifMatch)) {
            throw new VersionReservationDepasseeException();
        }

        entite.modifierClient(nomClient, prenomClient);

        return entite.versDomaine();
    }

    @Override
    public void annuler(String reservationId, String agenceId) {
        ReservationEntite entite =
                trouverEtVerrouiller(reservationId, agenceId);

        entite.annuler();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estOffreReservee(String offreId) {
        return reservations.existsByOffre_IdAndStatut(
                offreId,
                StatutReservation.CONFIRMEE
        );
    }

    private ReservationEntite trouverEtVerrouiller(
            String reservationId,
            String agenceId
    ) {
        ReservationEntite entite = reservations
                .trouverPourModification(reservationId)
                .orElseThrow(
                        () -> new ReservationIntrouvableException(
                                reservationId
                        )
                );

        if (!entite.versDomaine().agenceId().equals(agenceId)) {
            throw new AccesReservationRefuseException();
        }

        return entite;
    }
}