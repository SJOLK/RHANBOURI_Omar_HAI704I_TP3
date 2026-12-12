package fr.umontpellier.hai704i.comparateur.domaine;

public record DemandeReservationComparateur(
        String agenceId,
        String cleIdempotence,
        String offreId,
        String nomClient,
        String prenomClient
) {
}