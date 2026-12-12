package fr.umontpellier.hai704i.comparateur.service;

import fr.umontpellier.hai704i.comparateur.client.ClientAgence;
import fr.umontpellier.hai704i.comparateur.client.RegistreAgences;
import fr.umontpellier.hai704i.comparateur.client.dto.CreationReservationAgenceDto;
import fr.umontpellier.hai704i.comparateur.client.dto.ReservationAgenceDto;
import fr.umontpellier.hai704i.comparateur.domaine.DemandeReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domaine.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatReservationComparateur;
import fr.umontpellier.hai704i.comparateur.client.dto.ReponseReservationAgence;
import org.springframework.stereotype.Service;
import fr.umontpellier.hai704i.comparateur.client.dto.ModificationReservationAgenceDto;

import java.util.UUID;

@Service
public class ReservationComparateurService {

    private final RegistreAgences registreAgences;

    public ReservationComparateurService(
            RegistreAgences registreAgences
    ) {
        this.registreAgences = registreAgences;
    }

    public DemandeReservationComparateur preparer(
            OffreComparee proposition,
            String nomClient,
            String prenomClient
    ) {
        if (proposition == null || proposition.offre() == null) {
            throw new IllegalArgumentException(
                    "Une offre doit être sélectionnée."
            );
        }

        if (nomClient == null || nomClient.isBlank()
                || prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires."
            );
        }

        registreAgences.trouver(proposition.agenceId());

        return new DemandeReservationComparateur(
                proposition.agenceId(),
                UUID.randomUUID().toString(),
                proposition.offre().id(),
                nomClient.trim(),
                prenomClient.trim()
        );
    }

    public ResultatReservationComparateur envoyer(
            DemandeReservationComparateur demande
    ) {
        if (demande == null) {
            throw new IllegalArgumentException(
                    "La demande de réservation est obligatoire."
            );
        }

        ClientAgence client = registreAgences.trouver(
                demande.agenceId()
        );

        CreationReservationAgenceDto corps =
                new CreationReservationAgenceDto(
                        demande.offreId(),
                        demande.nomClient(),
                        demande.prenomClient()
                );

        ReponseReservationAgence reponse =
                client.reserver(
                        demande.cleIdempotence(),
                        corps
                );

        return new ResultatReservationComparateur(
                demande.agenceId(),
                reponse.reservation(),
                reponse.nouvelleCreation(),
                reponse.emplacement(),
                reponse.etag()
        );
    }
    public ResultatReservationComparateur consulter(
            String agenceId,
            String reservationId
    ) {
        verifierReference(agenceId, reservationId);
        ClientAgence client = registreAgences.trouver(agenceId);

        ReponseReservationAgence reponse =
                client.consulterReservation(reservationId);

        return new ResultatReservationComparateur(
                agenceId,
                reponse.reservation(),
                false,
                reponse.emplacement(),
                reponse.etag()
        );
    }
    public ResultatReservationComparateur modifier(
            String agenceId,
            String reservationId,
            String ifMatch,
            String nomClient,
            String prenomClient
    ) {
        verifierReference(agenceId, reservationId);

        if (ifMatch == null || ifMatch.isBlank()) {
            throw new IllegalArgumentException(
                    "Consultez la réservation avant de la modifier."
            );
        }

        if (nomClient == null || nomClient.isBlank()
                || prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires."
            );
        }

        ClientAgence client = registreAgences.trouver(agenceId);

        ReponseReservationAgence reponse =
                client.modifierReservation(
                        reservationId,
                        ifMatch,
                        new ModificationReservationAgenceDto(
                                nomClient.trim(),
                                prenomClient.trim()
                        )
                );

        return new ResultatReservationComparateur(
                agenceId,
                reponse.reservation(),
                false,
                reponse.emplacement(),
                reponse.etag()
        );
    }

    public void annuler(String agenceId, String reservationId) {
        verifierReference(agenceId, reservationId);

        registreAgences.trouver(agenceId)
                .annulerReservation(reservationId);
    }

    private void verifierReference(
            String agenceId,
            String reservationId
    ) {
        if (agenceId == null || agenceId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'agence est obligatoire."
            );
        }

        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException(
                    "La référence de réservation est obligatoire."
            );
        }
    }
}