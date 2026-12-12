package fr.umontpellier.hai704i.hotel.depot.jpa;

import fr.umontpellier.hai704i.hotel.domaine.Offre;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "offres")
public class OffreEntite {

    @Id
    private String id;

    @Column(nullable = false)
    private String nomHotel;

    @Column(nullable = false)
    private String ville;

    @Column(nullable = false)
    private String libelleChambre;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Column(nullable = false)
    private int nbPersonnes;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixTotal;

    @Column(nullable = false)
    private String photoNom;

    protected OffreEntite() {
        // Constructeur requis par JPA.
    }

    public static OffreEntite depuis(Offre offre) {
        OffreEntite entite = new OffreEntite();

        entite.id = offre.id();
        entite.nomHotel = offre.nomHotel();
        entite.ville = offre.ville();
        entite.libelleChambre = offre.libelleChambre();
        entite.dateDebut = offre.dateDebut();
        entite.dateFin = offre.dateFin();
        entite.nbPersonnes = offre.nbPersonnes();
        entite.prixTotal = offre.prixTotal();
        entite.photoNom = offre.photoNom();

        return entite;
    }

    public Offre versDomaine() {
        return new Offre(
                id,
                nomHotel,
                ville,
                libelleChambre,
                dateDebut,
                dateFin,
                nbPersonnes,
                prixTotal,
                photoNom
        );
    }
}