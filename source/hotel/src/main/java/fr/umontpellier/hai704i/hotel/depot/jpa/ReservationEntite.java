package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.domaine.Reservation;
import fr.umontpellier.hai704i.hotel.domaine.StatutReservation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
public class ReservationEntite {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreEntite offre;

    @Column(nullable = false)
    private String agenceId;

    @Column(nullable = false)
    private String nomClient;

    @Column(nullable = false)
    private String prenomClient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @Column(nullable = false)
    private long version;

    protected ReservationEntite() {
        // Constructeur requis par JPA.
    }

    public static ReservationEntite depuis(
            Reservation reservation,
            OffreEntite offre
    ) {
        ReservationEntite entite = new ReservationEntite();

        entite.id = reservation.id();
        entite.offre = offre;
        entite.agenceId = reservation.agenceId();
        entite.nomClient = reservation.nomClient();
        entite.prenomClient = reservation.prenomClient();
        entite.statut = reservation.statut();
        entite.version = reservation.version();

        return entite;
    }

    public Reservation versDomaine() {
        return new Reservation(
                id,
                offre.versDomaine(),
                agenceId,
                nomClient,
                prenomClient,
                statut,
                version
        );
    }

    public void modifierClient(String nomClient, String prenomClient) {
        this.nomClient = nomClient;
        this.prenomClient = prenomClient;
        this.version++;
    }

    public void annuler() {
        if (statut != StatutReservation.ANNULEE) {
            statut = StatutReservation.ANNULEE;
            version++;
        }
    }
}