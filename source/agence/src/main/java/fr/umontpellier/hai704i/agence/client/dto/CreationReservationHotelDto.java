package fr.umontpellier.hai704i.agence.client.dto;

public record CreationReservationHotelDto(
        String offreId,
        String nomClient,
        String prenomClient
) {
}