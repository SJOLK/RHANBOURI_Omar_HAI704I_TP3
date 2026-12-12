package fr.umontpellier.hai704i.agence.client.dto;

import java.net.URI;

public record ReponseReservationHotel(
        ReservationHotelDto reservation,
        boolean nouvelleCreation,
        String etag,
        URI emplacement
) {
}