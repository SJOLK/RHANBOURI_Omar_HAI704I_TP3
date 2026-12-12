package fr.umontpellier.hai704i.hotel;

import fr.umontpellier.hai704i.hotel.depot.OffreDepot;
import fr.umontpellier.hai704i.hotel.depot.ReservationDepot;
import fr.umontpellier.hai704i.hotel.domaine.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:reservation-jpa-tests",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@ActiveProfiles("jpa")
class ReservationJpaTests {

    @Autowired
    private OffreDepot offres;

    @Autowired
    private ReservationDepot reservations;

    @Test
    void reservationRejeuConflitModificationEtAnnulation() {
        Offre offre = offres.trouverParId("O1").orElseThrow();

        String cle = UUID.randomUUID().toString();

        DemandeReservation demande = new DemandeReservation(
                "AGENCE2",
                cle,
                offre.id(),
                "RHANBOURI",
                "Omar"
        );

        Reservation proposition = new Reservation(
                UUID.randomUUID().toString(),
                offre,
                "AGENCE2",
                "RHANBOURI",
                "Omar",
                StatutReservation.CONFIRMEE,
                1L
        );

        ResultatCreationReservation creation =
                reservations.creerOuRetrouver(proposition, demande);

        String id = creation.reservation().id();

        assertTrue(creation.nouvelleCreation());
        assertTrue(reservations.estOffreReservee(offre.id()));

        // Le rejeu rend la reservation existante.
        ResultatCreationReservation rejeu =
                reservations.creerOuRetrouver(proposition, demande);

        assertFalse(rejeu.nouvelleCreation());
        assertEquals(id, rejeu.reservation().id());

        // Meme cle, contenu different : conflit.
        DemandeReservation demandeDifferente = new DemandeReservation(
                "AGENCE2",
                cle,
                offre.id(),
                "AutreNom",
                "Omar"
        );

        assertThrows(
                ConflitDemandeException.class,
                () -> reservations.creerOuRetrouver(
                        proposition,
                        demandeDifferente
                )
        );

        // Une autre demande ne peut pas prendre l'offre occupee.
        DemandeReservation autreDemande = new DemandeReservation(
                "AGENCE2",
                UUID.randomUUID().toString(),
                offre.id(),
                "AutreClient",
                "Test"
        );

        Reservation autreProposition = new Reservation(
                UUID.randomUUID().toString(),
                offre,
                "AGENCE2",
                "AutreClient",
                "Test",
                StatutReservation.CONFIRMEE,
                1L
        );

        assertThrows(
                OffreIndisponibleException.class,
                () -> reservations.creerOuRetrouver(
                        autreProposition,
                        autreDemande
                )
        );

        // La modification valide augmente la version.
        Reservation modification = reservations.modifierClient(
                id,
                "AGENCE2",
                "\"1\"",
                "RHANBOURI",
                "OmarModifie"
        );

        assertEquals(2L, modification.version());

        // L'ancienne version ne doit plus permettre d'ecriture.
        assertThrows(
                VersionReservationDepasseeException.class,
                () -> reservations.modifierClient(
                        id,
                        "AGENCE2",
                        "\"1\"",
                        "AutreNom",
                        "Test"
                )
        );

        Reservation relue = reservations.trouverParId(id).orElseThrow();
        assertEquals("OmarModifie", relue.prenomClient());
        assertEquals(2L, relue.version());

        // Deux annulations : un seul changement de version.
        reservations.annuler(id, "AGENCE2");
        reservations.annuler(id, "AGENCE2");

        Reservation annulee = reservations.trouverParId(id).orElseThrow();

        assertEquals(StatutReservation.ANNULEE, annulee.statut());
        assertEquals(3L, annulee.version());
        assertFalse(reservations.estOffreReservee(offre.id()));
    }
}