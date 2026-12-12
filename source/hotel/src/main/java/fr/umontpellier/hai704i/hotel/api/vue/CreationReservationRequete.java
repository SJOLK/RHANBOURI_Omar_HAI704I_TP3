package fr.umontpellier.hai704i.hotel.api.vue;

public record CreationReservationRequete(
        String offreId,
        String nomClient,
        String prenomClient
) {
}