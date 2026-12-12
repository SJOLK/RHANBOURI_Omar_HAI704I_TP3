package fr.umontpellier.hai704i.hotel.depot.memoire;

import fr.umontpellier.hai704i.hotel.depot.ReservationDepot;
import fr.umontpellier.hai704i.hotel.domaine.ConflitDemandeException;
import fr.umontpellier.hai704i.hotel.domaine.DemandeReservation;
import fr.umontpellier.hai704i.hotel.domaine.DemandeReservationEnregistree;
import fr.umontpellier.hai704i.hotel.domaine.OffreIndisponibleException;
import fr.umontpellier.hai704i.hotel.domaine.Reservation;
import fr.umontpellier.hai704i.hotel.domaine.ResultatCreationReservation;
import fr.umontpellier.hai704i.hotel.domaine.StatutReservation;
import org.springframework.stereotype.Repository;

import fr.umontpellier.hai704i.hotel.domaine.AccesReservationRefuseException;
import fr.umontpellier.hai704i.hotel.domaine.ReservationIntrouvableException;
import fr.umontpellier.hai704i.hotel.domaine.VersionReservationDepasseeException;

import org.springframework.context.annotation.Profile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
@Profile("!jpa")
public class ReservationDepotMemoire implements ReservationDepot {

    private final Map<String, Reservation> reservations = new HashMap<>();

    private final Map<
            String,
            Map<String, DemandeReservationEnregistree>
            > demandesParAgence = new HashMap<>();

    @Override
    public synchronized Optional<Reservation> trouverParId(String id) {
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public synchronized ResultatCreationReservation creerOuRetrouver(
            Reservation proposition,
            DemandeReservation demande
    ) {
        Map<String, DemandeReservationEnregistree> demandesAgence =
                demandesParAgence.get(demande.agenceId());

        if (demandesAgence != null) {
            DemandeReservationEnregistree existante =
                    demandesAgence.get(demande.cleIdempotence());

            if (existante != null) {
                if (!existante.demande().equals(demande)) {
                    throw new ConflitDemandeException();
                }

                Reservation reservation =
                        reservations.get(existante.reservationId());

                return new ResultatCreationReservation(
                        reservation,
                        false
                );
            }
        }

        boolean offreOccupee = reservations.values().stream()
                .anyMatch(reservation ->
                        reservation.statut() == StatutReservation.CONFIRMEE
                                && reservation.offre().id()
                                .equals(demande.offreId())
                );

        if (offreOccupee) {
            throw new OffreIndisponibleException(demande.offreId());
        }

        if (reservations.containsKey(proposition.id())) {
            throw new IllegalStateException(
                    "L'identifiant de réservation existe déjà."
            );
        }

        reservations.put(proposition.id(), proposition);

        demandesParAgence
                .computeIfAbsent(
                        demande.agenceId(),
                        agenceId -> new HashMap<>()
                )
                .put(
                        demande.cleIdempotence(),
                        new DemandeReservationEnregistree(
                                demande,
                                proposition.id()
                        )
                );

        return new ResultatCreationReservation(proposition, true);
    }
    @Override
    public synchronized Reservation modifierClient(
            String reservationId,
            String agenceId,
            String ifMatch,
            String nomClient,
            String prenomClient
    ) {
        Reservation actuelle = reservations.get(reservationId);

        if (actuelle == null) {
            throw new ReservationIntrouvableException(reservationId);
        }

        if (!actuelle.agenceId().equals(agenceId)) {
            throw new AccesReservationRefuseException();
        }

        String etagActuel = "\"" + actuelle.version() + "\"";

        if (!etagActuel.equals(ifMatch)) {
            throw new VersionReservationDepasseeException();
        }

        Reservation modifiee = new Reservation(
                actuelle.id(),
                actuelle.offre(),
                actuelle.agenceId(),
                nomClient,
                prenomClient,
                actuelle.statut(),
                actuelle.version() + 1
        );

        reservations.put(reservationId, modifiee);

        return modifiee;
    }
    @Override
    public synchronized void annuler(
            String reservationId,
            String agenceId
    ) {
        Reservation actuelle = reservations.get(reservationId);

        if (actuelle == null) {
            throw new ReservationIntrouvableException(reservationId);
        }

        if (!actuelle.agenceId().equals(agenceId)) {
            throw new AccesReservationRefuseException();
        }

        if (actuelle.statut() == StatutReservation.ANNULEE) {
            return;
        }

        Reservation annulee = new Reservation(
                actuelle.id(),
                actuelle.offre(),
                actuelle.agenceId(),
                actuelle.nomClient(),
                actuelle.prenomClient(),
                StatutReservation.ANNULEE,
                actuelle.version() + 1
        );

        reservations.put(reservationId, annulee);
    }
    @Override
    public synchronized boolean estOffreReservee(String offreId) {
        return reservations.values()
                .stream()
                .anyMatch(reservation ->
                        reservation.offre().id().equals(offreId)
                                && reservation.statut() == StatutReservation.CONFIRMEE
                );
    }
}