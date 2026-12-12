package fr.umontpellier.hai704i.comparateur.domaine;

import fr.umontpellier.hai704i.comparateur.client.dto.ReservationAgenceDto;

import java.net.URI;

public record ResultatReservationComparateur(
        String agenceId,
        ReservationAgenceDto reservation,
        boolean nouvelleCreation,
        URI location,
        String etag
) {
}