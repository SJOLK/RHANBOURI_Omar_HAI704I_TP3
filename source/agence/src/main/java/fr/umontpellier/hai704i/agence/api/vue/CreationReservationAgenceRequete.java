package fr.umontpellier.hai704i.agence.api.vue;

public record CreationReservationAgenceRequete(
        String offreId,
        String nomClient,
        String prenomClient
) {
}