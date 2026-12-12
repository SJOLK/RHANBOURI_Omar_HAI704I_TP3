package fr.umontpellier.hai704i.hotel.service;

import fr.umontpellier.hai704i.hotel.depot.OffreDepot;
import fr.umontpellier.hai704i.hotel.depot.ReservationDepot;
import fr.umontpellier.hai704i.hotel.domaine.DemandeReservation;
import fr.umontpellier.hai704i.hotel.domaine.Offre;
import fr.umontpellier.hai704i.hotel.domaine.OffreIntrouvableException;
import fr.umontpellier.hai704i.hotel.domaine.Reservation;
import fr.umontpellier.hai704i.hotel.domaine.ResultatCreationReservation;
import fr.umontpellier.hai704i.hotel.domaine.StatutReservation;
import org.springframework.stereotype.Service;

import fr.umontpellier.hai704i.hotel.domaine.AccesReservationRefuseException;
import fr.umontpellier.hai704i.hotel.domaine.ReservationIntrouvableException;
import fr.umontpellier.hai704i.hotel.domaine.PreconditionRequiseException;

import java.util.UUID;

@Service
public class ReservationService {

    private final OffreDepot offreDepot;
    private final ReservationDepot reservationDepot;
    private final AuthentificationAgenceService authentification;

    public ReservationService(
            OffreDepot offreDepot,
            ReservationDepot reservationDepot,
            AuthentificationAgenceService authentification
    ) {
        this.offreDepot = offreDepot;
        this.reservationDepot = reservationDepot;
        this.authentification = authentification;
    }

    public ResultatCreationReservation creer(
            String agenceId,
            String secret,
            String cleIdempotence,
            String offreId,
            String nomClient,
            String prenomClient
    ) {
        authentification.verifier(agenceId, secret);

        if (cleIdempotence == null || cleIdempotence.isBlank()) {
            throw new IllegalArgumentException(
                    "La clé d'idempotence est obligatoire."
            );
        }

        if (offreId == null || offreId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire."
            );
        }

        if (nomClient == null || nomClient.isBlank()
                || prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires."
            );
        }

        DemandeReservation demande = new DemandeReservation(
                agenceId,
                cleIdempotence,
                offreId,
                nomClient.trim(),
                prenomClient.trim()
        );

        Offre offre = offreDepot.trouverParId(offreId)
                .orElseThrow(() -> new OffreIntrouvableException(offreId));

        Reservation proposition = new Reservation(
                UUID.randomUUID().toString(),
                offre,
                agenceId,
                demande.nomClient(),
                demande.prenomClient(),
                StatutReservation.CONFIRMEE,
                1L
        );

        return reservationDepot.creerOuRetrouver(
                proposition,
                demande
        );
    }
    public Reservation consulter(
            String agenceId,
            String secret,
            String reservationId
    ) {
        authentification.verifier(agenceId, secret);

        Reservation reservation = reservationDepot
                .trouverParId(reservationId)
                .orElseThrow(
                        () -> new ReservationIntrouvableException(reservationId)
                );

        if (!reservation.agenceId().equals(agenceId)) {
            throw new AccesReservationRefuseException();
        }

        return reservation;
    }
    public Reservation modifierClient(
            String agenceId,
            String secret,
            String reservationId,
            String ifMatch,
            String nomClient,
            String prenomClient
    ) {
        authentification.verifier(agenceId, secret);

        if (ifMatch == null || ifMatch.isBlank()) {
            throw new PreconditionRequiseException();
        }

        if (nomClient == null || nomClient.isBlank()
                || prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires."
            );
        }

        return reservationDepot.modifierClient(
                reservationId,
                agenceId,
                ifMatch,
                nomClient.trim(),
                prenomClient.trim()
        );
    }
    public void annuler(
            String agenceId,
            String secret,
            String reservationId
    ) {
        authentification.verifier(agenceId, secret);

        reservationDepot.annuler(reservationId, agenceId);
    }
}