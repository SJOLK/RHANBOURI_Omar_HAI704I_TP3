package fr.umontpellier.hai704i.hotel;

import fr.umontpellier.hai704i.hotel.depot.memoire.OffreDepotMemoire;
import fr.umontpellier.hai704i.hotel.depot.memoire.ReservationDepotMemoire;
import fr.umontpellier.hai704i.hotel.domaine.*;
import fr.umontpellier.hai704i.hotel.service.AuthentificationAgenceService;
import fr.umontpellier.hai704i.hotel.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationMetierTests {

    private ReservationService service;
    private ReservationDepotMemoire depot;

    @BeforeEach
    void preparer() {
        depot = new ReservationDepotMemoire();

        service = new ReservationService(
                new OffreDepotMemoire(),
                depot,
                new AuthentificationAgenceService(
                        "demo-agence1",
                        "demo-agence2"
                )
        );
    }

    @Test
    void rejeuIdentiqueRetrouveLaMemeReservation() {
        var creation = service.creer(
                "AGENCE2", "demo-agence2",
                "cle-creation", "O3", "RHANBOURI", "Omar"
        );

        var rejeu = service.creer(
                "AGENCE2", "demo-agence2",
                "cle-creation", "O3", "RHANBOURI", "Omar"
        );

        assertTrue(creation.nouvelleCreation());
        assertFalse(rejeu.nouvelleCreation());
        assertEquals(
                creation.reservation().id(),
                rejeu.reservation().id()
        );

        assertThrows(
                ConflitDemandeException.class,
                () -> service.creer(
                        "AGENCE2", "demo-agence2",
                        "cle-creation", "O3", "AUTRE", "Omar"
                )
        );

        assertThrows(
                OffreIndisponibleException.class,
                () -> service.creer(
                        "AGENCE2", "demo-agence2",
                        "autre-cle", "O3", "AUTRE", "Client"
                )
        );
    }

    @Test
    void refusAuthentificationNeReservePasLOffre() {
        assertThrows(
                AuthentificationRefuseeException.class,
                () -> service.creer(
                        "AGENCE2", "secret-incorrect",
                        "cle-refusee", "O3", "RHANBOURI", "Omar"
                )
        );

        assertThrows(
                AuthentificationRefuseeException.class,
                () -> service.creer(
                        "AGENCE_INCONNUE", "demo-inconnu",
                        "cle-inconnue", "O3", "RHANBOURI", "Omar"
                )
        );

        assertFalse(depot.estOffreReservee("O3"));

        var creation = service.creer(
                "AGENCE2", "demo-agence2",
                "cle-valide", "O3", "RHANBOURI", "Omar"
        );

        assertTrue(creation.nouvelleCreation());
    }

    @Test
    void modificationExigeLaBonneVersionEtLeBonProprietaire() {
        String id = service.creer(
                "AGENCE2", "demo-agence2",
                "cle-version", "O3", "RHANBOURI", "Omar"
        ).reservation().id();

        assertThrows(
                AccesReservationRefuseException.class,
                () -> service.consulter(
                        "AGENCE1", "demo-agence1", id
                )
        );

        assertThrows(
                AccesReservationRefuseException.class,
                () -> service.modifierClient(
                        "AGENCE1", "demo-agence1", id,
                        "\"1\"", "AUTRE", "Client"
                )
        );

        assertThrows(
                PreconditionRequiseException.class,
                () -> service.modifierClient(
                        "AGENCE2", "demo-agence2", id,
                        null, "RHANBOURI", "OmarModifie"
                )
        );

        var modification = service.modifierClient(
                "AGENCE2", "demo-agence2", id,
                "\"1\"", "RHANBOURI", "OmarModifie"
        );

        assertEquals(2L, modification.version());

        assertThrows(
                VersionReservationDepasseeException.class,
                () -> service.modifierClient(
                        "AGENCE2", "demo-agence2", id,
                        "\"1\"", "AUTRE", "Client"
                )
        );

        var actuelle = service.consulter(
                "AGENCE2", "demo-agence2", id
        );

        assertEquals("OmarModifie", actuelle.prenomClient());
        assertEquals(2L, actuelle.version());
    }

    @Test
    void annulationRepeteeLibereLOffreUneSeuleFois() {
        String id = service.creer(
                "AGENCE2", "demo-agence2",
                "cle-annulation", "O3", "RHANBOURI", "Omar"
        ).reservation().id();

        assertThrows(
                AccesReservationRefuseException.class,
                () -> service.annuler(
                        "AGENCE1", "demo-agence1", id
                )
        );

        assertTrue(depot.estOffreReservee("O3"));

        service.annuler("AGENCE2", "demo-agence2", id);
        service.annuler("AGENCE2", "demo-agence2", id);

        var annulee = service.consulter(
                "AGENCE2", "demo-agence2", id
        );

        assertEquals(StatutReservation.ANNULEE, annulee.statut());
        assertEquals(2L, annulee.version());
        assertFalse(depot.estOffreReservee("O3"));

        var nouvelle = service.creer(
                "AGENCE2", "demo-agence2",
                "nouvelle-cle", "O3", "AUTRE", "Client"
        );

        assertTrue(nouvelle.nouvelleCreation());
        assertNotEquals(id, nouvelle.reservation().id());
    }
}