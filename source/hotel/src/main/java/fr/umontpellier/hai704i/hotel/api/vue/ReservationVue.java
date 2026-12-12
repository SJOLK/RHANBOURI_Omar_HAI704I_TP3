package fr.umontpellier.hai704i.hotel.api.vue;

import fr.umontpellier.hai704i.hotel.domaine.Reservation;

import java.math.BigDecimal;

public record ReservationVue(
        String id,
        String offreId,
        String nomClient,
        String prenomClient,
        BigDecimal prixTotal,
        String devise,
        String statut
) {

    public static ReservationVue depuis(Reservation reservation) {
        return new ReservationVue(
                reservation.id(),
                reservation.offre().id(),
                reservation.nomClient(),
                reservation.prenomClient(),
                reservation.offre().prixTotal(),
                "EUR",
                reservation.statut().name()
        );
    }
}