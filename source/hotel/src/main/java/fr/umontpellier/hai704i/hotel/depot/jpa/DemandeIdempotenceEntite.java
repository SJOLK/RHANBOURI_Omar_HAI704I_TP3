package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.domaine.DemandeReservation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "demandes_idempotence",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_demande_agence_cle",
                columnNames = {"agence_id", "cle_idempotence"}
        )
)
public class DemandeIdempotenceEntite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agence_id", nullable = false)
    private String agenceId;

    @Column(name = "cle_idempotence", nullable = false)
    private String cleIdempotence;

    @Column(nullable = false)
    private String offreId;

    @Column(nullable = false)
    private String nomClient;

    @Column(nullable = false)
    private String prenomClient;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private ReservationEntite reservation;

    protected DemandeIdempotenceEntite() {
        // Constructeur requis par JPA.
    }

    public static DemandeIdempotenceEntite depuis(
            DemandeReservation demande,
            ReservationEntite reservation
    ) {
        DemandeIdempotenceEntite entite =
                new DemandeIdempotenceEntite();

        entite.agenceId = demande.agenceId();
        entite.cleIdempotence = demande.cleIdempotence();
        entite.offreId = demande.offreId();
        entite.nomClient = demande.nomClient();
        entite.prenomClient = demande.prenomClient();
        entite.reservation = reservation;

        return entite;
    }

    public DemandeReservation versDemande() {
        return new DemandeReservation(
                agenceId,
                cleIdempotence,
                offreId,
                nomClient,
                prenomClient
        );
    }

    public ReservationEntite getReservation() {
        return reservation;
    }
}