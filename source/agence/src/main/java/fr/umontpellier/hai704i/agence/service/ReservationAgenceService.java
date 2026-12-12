package fr.umontpellier.hai704i.agence.service;

import fr.umontpellier.hai704i.agence.client.ClientHotel;
import fr.umontpellier.hai704i.agence.client.dto.CreationReservationHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.ReponseReservationHotel;
import fr.umontpellier.hai704i.agence.client.dto.ReservationHotelDto;
import fr.umontpellier.hai704i.agence.domaine.ReservationAgence;
import fr.umontpellier.hai704i.agence.domaine.ResultatReservationAgence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import fr.umontpellier.hai704i.agence.domaine.ResultatConsultationReservationAgence;
import fr.umontpellier.hai704i.agence.client.RegistreHotels;
import fr.umontpellier.hai704i.agence.client.dto.ModificationReservationHotelDto;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ReservationAgenceService {

    private final RegistreHotels registreHotels;
    private final String nomAgence;
    private final BigDecimal marge;

    public ReservationAgenceService(
            RegistreHotels registreHotels,
            @Value("${agence.nom}") String nomAgence,
            @Value("${agence.marge}") BigDecimal marge
    ) {
        if (marge.signum() < 0) {
            throw new IllegalArgumentException(
                    "La marge de l'agence ne peut pas être négative."
            );
        }

        this.registreHotels = registreHotels;
        this.nomAgence = nomAgence;
        this.marge = marge;
    }

    public ResultatReservationAgence reserver(
            String cleIdempotence,
            String offreId,
            String nomClient,
            String prenomClient
    ) {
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

        String[] parties = offreId.split(":", -1);

        if (parties.length != 2
                || parties[0].isBlank()
                || parties[1].isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre doit avoir la forme hotelId:offreId."
            );
        }

        String hotelId = parties[0];
        ClientHotel clientHotel = registreHotels.trouver(hotelId);

        CreationReservationHotelDto demande =
                new CreationReservationHotelDto(
                        parties[1],
                        nomClient.trim(),
                        prenomClient.trim()
                );

        ReponseReservationHotel reponse =
                clientHotel.reserver(cleIdempotence, demande);

        ReservationHotelDto reservationHotel = reponse.reservation();

        BigDecimal prixAgence = reservationHotel.prixTotal()
                .multiply(BigDecimal.ONE.add(marge))
                .setScale(2, RoundingMode.HALF_UP);

        ReservationAgence reservation = new ReservationAgence(
                hotelId + ":" + reservationHotel.id(),
                hotelId + ":" + reservationHotel.offreId(),
                nomAgence,
                reservationHotel.nomClient(),
                reservationHotel.prenomClient(),
                prixAgence,
                reservationHotel.devise(),
                reservationHotel.statut()
        );

        return new ResultatReservationAgence(
                reservation,
                reponse.nouvelleCreation(),
                reponse.etag()
        );
    }
    public ResultatConsultationReservationAgence consulter(
            String reservationId
    ) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est obligatoire."
            );
        }

        String[] parties = reservationId.split(":", -1);

        if (parties.length != 2
                || parties[0].isBlank()
                || parties[1].isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation doit avoir la forme hotelId:reservationId."
            );
        }

        String hotelId = parties[0];
        ClientHotel clientHotel = registreHotels.trouver(hotelId);

        ReponseReservationHotel reponse =
                clientHotel.consulterReservation(parties[1]);

        ReservationHotelDto reservationHotel = reponse.reservation();

        BigDecimal prixAgence = reservationHotel.prixTotal()
                .multiply(BigDecimal.ONE.add(marge))
                .setScale(2, RoundingMode.HALF_UP);

        ReservationAgence reservation = new ReservationAgence(
                hotelId + ":" + reservationHotel.id(),
                hotelId + ":" + reservationHotel.offreId(),
                nomAgence,
                reservationHotel.nomClient(),
                 reservationHotel.prenomClient(),
                prixAgence,
                reservationHotel.devise(),
                reservationHotel.statut()
        );

        return new ResultatConsultationReservationAgence(
                reservation,
                reponse.etag()
        );
    }
    public ResultatConsultationReservationAgence modifier(
            String reservationId,
            String ifMatch,
            String nomClient,
            String prenomClient
    ) {
        String[] parties = decomposerReservationId(reservationId);

        if (nomClient == null || nomClient.isBlank()
                || prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires."
            );
        }

        ClientHotel clientHotel = registreHotels.trouver(parties[0]);

        ReponseReservationHotel reponse =
                clientHotel.modifierReservation(
                        parties[1],
                        ifMatch,
                        new ModificationReservationHotelDto(
                                nomClient.trim(),
                                prenomClient.trim()
                        )
                );

        ReservationHotelDto reservationHotel = reponse.reservation();

        BigDecimal prixAgence = reservationHotel.prixTotal()
                .multiply(BigDecimal.ONE.add(marge))
                .setScale(2, RoundingMode.HALF_UP);

        ReservationAgence reservation = new ReservationAgence(
                parties[0] + ":" + reservationHotel.id(),
                parties[0] + ":" + reservationHotel.offreId(),
                nomAgence,
                reservationHotel.nomClient(),
                reservationHotel.prenomClient(),
                prixAgence,
                reservationHotel.devise(),
                reservationHotel.statut()
        );

        return new ResultatConsultationReservationAgence(
                reservation,
                reponse.etag()
        );
    }

    public void annuler(String reservationId) {
        String[] parties = decomposerReservationId(reservationId);

        registreHotels.trouver(parties[0])
                .annulerReservation(parties[1]);
    }

    private String[] decomposerReservationId(String reservationId) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est obligatoire."
            );
        }

        String[] parties = reservationId.split(":", -1);

        if (parties.length != 2
                || parties[0].isBlank()
                || parties[1].isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant doit avoir la forme hotelId:reservationId."
            );
        }

        return parties;
    }
}