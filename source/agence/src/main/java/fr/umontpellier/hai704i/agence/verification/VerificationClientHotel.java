package fr.umontpellier.hai704i.agence.verification;

import fr.umontpellier.hai704i.agence.client.ClientHotel;
import fr.umontpellier.hai704i.agence.client.dto.OffreHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.OffresHotelDto;
import fr.umontpellier.hai704i.agence.domaine.EchecHotelException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import fr.umontpellier.hai704i.agence.client.RegistreHotels;

import java.time.LocalDate;

@Component
@Profile("verification-client")
public class VerificationClientHotel implements CommandLineRunner {

    private final ClientHotel clientHotel;

    public VerificationClientHotel(RegistreHotels registreHotels) {
        this.clientHotel = registreHotels.trouver("H1");
    }

    @Override
    public void run(String... args) {
        try {
            ResponseEntity<OffresHotelDto> reponse =
                    clientHotel.rechercher(
                            "Montpellier",
                            LocalDate.of(2027, 1, 6),
                            LocalDate.of(2027, 1, 8),
                            2
                    );

            System.out.println(
                    "Statut hôtel : " + reponse.getStatusCode().value()
            );

            System.out.println(
                    "Content-Type hôtel : "
                            + reponse.getHeaders().getContentType()
            );

            OffresHotelDto corps = reponse.getBody();

            if (corps == null) {
                System.out.println("Le corps de la réponse est absent.");
                return;
            }

            System.out.println(
                    "Nombre d'offres : " + corps.offres().size()
            );

            for (OffreHotelDto offre : corps.offres()) {
                System.out.println(
                        offre.id() + " | "
                                + offre.nomHotel() + " | "
                                + offre.prixTotal() + " "
                                + offre.devise()
                );
            }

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