package fr.umontpellier.hai704i.hotel.domaine;

public record DemandeReservation(
        String agenceId,
        String cleIdempotence,
        String offreId,
        String nomClient,
        String prenomClient
) {
}