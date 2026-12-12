package fr.umontpellier.hai704i.agence.domaine;

public record ResultatConsultationReservationAgence(
        ReservationAgence reservation,
        String etag
) {
}