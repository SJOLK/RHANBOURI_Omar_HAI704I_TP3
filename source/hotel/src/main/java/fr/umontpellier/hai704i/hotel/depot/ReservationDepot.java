package fr.umontpellier.hai704i.hotel.depot;

import fr.umontpellier.hai704i.hotel.domaine.DemandeReservation;
import fr.umontpellier.hai704i.hotel.domaine.Reservation;
import fr.umontpellier.hai704i.hotel.domaine.ResultatCreationReservation;


import java.util.Optional;

public interface ReservationDepot {

    Optional<Reservation> trouverParId(String id);

    ResultatCreationReservation creerOuRetrouver(
            Reservation proposition,
            DemandeReservation demande
    );
    Reservation modifierClient(
            String reservationId,
            String agenceId,
            String ifMatch,
            String nomClient,
            String prenomClient
    );
    void annuler(String reservationId, String agenceId);
    boolean estOffreReservee(String offreId);
}