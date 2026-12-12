package fr.umontpellier.hai704i.comparateur.client.dto;

import java.net.URI;

public record ReponseReservationAgence(
        ReservationAgenceDto reservation,
        boolean nouvelleCreation,
        String etag,
        URI emplacement
) {
}