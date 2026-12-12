package fr.umontpellier.hai704i.agence.verification;

import fr.umontpellier.hai704i.agence.client.ClientHotel;
import fr.umontpellier.hai704i.agence.client.dto.CreationReservationHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.ReservationHotelDto;
import fr.umontpellier.hai704i.agence.domaine.EchecHotelException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import fr.umontpellier.hai704i.agence.client.dto.ReponseReservationHotel;
import org.springframework.stereotype.Component;
import fr.umontpellier.hai704i.agence.client.RegistreHotels;

@Component
@Profile("verification-reservation")
public class VerificationReservationHotel implements CommandLineRunner {

    private final ClientHotel clientHotel;

    public VerificationReservationHotel(RegistreHotels registreHotels) {
        this.clientHotel = registreHotels.trouver("H1");
    }

    @Override
    public void run(String... args) {
        CreationReservationHotelDto demande =
                new CreationReservationHotelDto(
                        "O2",
                        "Dupont",
                        "Jean"
                );

        String cle = "550e8400-e29b-41d4-a716-446655440010";

        try {
            ReponseReservationHotel reponse =
                    clientHotel.reserver(cle, demande);

            ReservationHotelDto reservation = reponse.reservation();

            System.out.println(
                    "Statut hôtel : " + (reponse.nouvelleCreation() ? 201 : 200)
            );
            System.out.println(
                    "Location : " + reponse.emplacement()
            );
            System.out.println(
                    "ETag : " + reponse.etag()
            );
            System.out.println(
                    reservation.id()
                            + " | " + reservation.offreId()
                            + " | " + reservation.prixTotal()
                            + " " + reservation.devise()
                            + " | " + reservation.statut()
            );
            ReponseReservationHotel consultation =
                    clientHotel.consulterReservation(reservation.id());

            ReservationHotelDto retrouvee = consultation.reservation();

            System.out.println(
                    "Statut consultation : "
                            + (consultation.nouvelleCreation() ? 201 : 200)
            );

            System.out.println(
                    "ETag consultation : "
                            + consultation.etag()
            );

            System.out.println(
                    "Réservation retrouvée : "
                            + retrouvee.id()
                            + " | " + retrouvee.nomClient()
                            + " " + retrouvee.prenomClient()
                            + " | " + retrouvee.statut()
            );

        } catch (EchecHotelException exception) {
            System.out.println(
                    "Incident hôtel : " + exception.getNature()
            );
            System.out.println(exception.getMessage());

            if (exception.getStatutDistant() != null) {
                System.out.println(
                        "Statut hôtel : " + exception.getStatutDistant()
                );
            }
        }
    }
}