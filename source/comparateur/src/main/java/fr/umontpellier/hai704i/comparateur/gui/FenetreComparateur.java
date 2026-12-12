package fr.umontpellier.hai704i.comparateur.gui;

import fr.umontpellier.hai704i.comparateur.domaine.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.service.ComparaisonService;
import fr.umontpellier.hai704i.comparateur.domaine.DemandeReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domaine.ResultatReservationComparateur;
import fr.umontpellier.hai704i.comparateur.service.ReservationComparateurService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class FenetreComparateur extends JFrame {

    private final ComparaisonService comparaisonService;

    private final JTextField ville = new JTextField("Montpellier", 14);
    private final JTextField debut = new JTextField("2027-01-10", 10);
    private final JTextField fin = new JTextField("2027-01-12", 10);

    private final JSpinner personnes =
            new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));

    private final JButton rechercher = new JButton("Rechercher");

    private final JLabel statut = new JLabel("Prêt.");

    private final JTextArea incidents = new JTextArea(5, 40);

    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{
                    "Agence", "Offre", "Hôtel", "Chambre", "Prix", "Devise"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    private final JTable tableau = new JTable(modele);

    private List<OffreComparee> offres = List.of();

    private final ReservationComparateurService reservationService;

    private final JButton reserver =
            new JButton("Réserver l'offre sélectionnée");

    private final JButton rejouer =
            new JButton("Rejouer la dernière demande");

    private DemandeReservationComparateur derniereDemande;

    private ResultatReservationComparateur reservationConsultee;

    private final JButton consulter =
            new JButton("Consulter");

    private final JButton modifier =
            new JButton("Modifier");

    private final JButton annuler =
            new JButton("Annuler");

    public FenetreComparateur(
            ComparaisonService comparaisonService,
            ReservationComparateurService reservationService
    ) {
        super("Comparateur de séjours");

        this.comparaisonService = comparaisonService;
        this.reservationService = reservationService;

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);

        JPanel contenu = new JPanel(new BorderLayout(12, 12));
        contenu.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JPanel entete = new JPanel(new BorderLayout(0, 16));

        JLabel titre = new JLabel("Comparer les séjours");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 24f));
        entete.add(titre, BorderLayout.NORTH);

        JPanel criteres = new JPanel(new FlowLayout(FlowLayout.LEFT));

        criteres.add(new JLabel("Ville"));
        criteres.add(ville);
        criteres.add(new JLabel("Début"));
        criteres.add(debut);
        criteres.add(new JLabel("Fin"));
        criteres.add(fin);
        criteres.add(new JLabel("Personnes"));
        criteres.add(personnes);
        criteres.add(rechercher);

        debut.setToolTipText("Format AAAA-MM-JJ");
        fin.setToolTipText("Format AAAA-MM-JJ");

        entete.add(criteres, BorderLayout.CENTER);
        contenu.add(entete, BorderLayout.NORTH);

        tableau.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tableau.setRowHeight(28);
        tableau.setFillsViewportHeight(true);

        contenu.add(new JScrollPane(tableau), BorderLayout.CENTER);

        incidents.setEditable(false);
        incidents.setLineWrap(true);
        incidents.setWrapStyleWord(true);

        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.add(statut, BorderLayout.NORTH);

        JScrollPane zoneIncidents = new JScrollPane(incidents);
        zoneIncidents.setBorder(
                BorderFactory.createTitledBorder("Incidents des fournisseurs")
        );
        bas.add(zoneIncidents, BorderLayout.CENTER);

        JButton quitter = new JButton("Quitter");
        quitter.addActionListener(evenement -> dispose());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(reserver);
        actions.add(rejouer);
        actions.add(consulter);
        actions.add(modifier);
        actions.add(annuler);
        actions.add(quitter);
        bas.add(actions, BorderLayout.SOUTH);

        contenu.add(bas, BorderLayout.SOUTH);
        setContentPane(contenu);

        rechercher.addActionListener(evenement -> lancerRecherche());
        reserver.addActionListener(evenement -> preparerReservation());


        rejouer.addActionListener(evenement -> {
            if (!rechercher.isEnabled()) {
                return;
            }

            if (derniereDemande == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Aucune demande à rejouer."
                );
                return;
            }

            envoyerReservation(derniereDemande);
        });
        consulter.addActionListener(evenement -> consulterReservation());
        modifier.addActionListener(evenement -> modifierReservation());
        annuler.addActionListener(evenement -> annulerReservation());
    }

    private void lancerRecherche() {
        final String villeRecherchee;
        final LocalDate dateDebut;
        final LocalDate dateFin;
        final int nombrePersonnes;

        try {
            villeRecherchee = ville.getText().trim();
            dateDebut = LocalDate.parse(debut.getText().trim());
            dateFin = LocalDate.parse(fin.getText().trim());
            nombrePersonnes = (Integer) personnes.getValue();

            if (villeRecherchee.isBlank()) {
                throw new IllegalArgumentException(
                        "La ville est obligatoire."
                );
            }

            if (!dateFin.isAfter(dateDebut)) {
                throw new IllegalArgumentException(
                        "La fin doit suivre la date de début."
                );
            }

        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vérifiez la ville, les dates au format AAAA-MM-JJ "
                            + "et le nombre de personnes.\n"
                            + exception.getMessage(),
                    "Critères invalides",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        rechercher.setEnabled(false);
        offres = List.of();
        modele.setRowCount(0);
        incidents.setText("");
        statut.setText("Recherche en cours…");

        new SwingWorker<ResultatComparaison, Void>() {

            @Override
            protected ResultatComparaison doInBackground() {
                // Appel du service existant, hors du thread graphique.
                return comparaisonService.rechercher(
                        villeRecherchee,
                        dateDebut,
                        dateFin,
                        nombrePersonnes
                );
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return;
                }

                rechercher.setEnabled(true);

                try {
                    afficherResultat(get());

                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    statut.setText("Recherche interrompue.");

                } catch (ExecutionException exception) {
                    statut.setText("La recherche a échoué.");

                    JOptionPane.showMessageDialog(
                            FenetreComparateur.this,
                            exception.getCause().getMessage(),
                            "Recherche impossible",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void afficherResultat(ResultatComparaison resultat) {
        offres = resultat.offres();

        for (OffreComparee proposition : offres) {
            var offre = proposition.offre();

            modele.addRow(new Object[]{
                    offre.nomAgence(),
                    offre.id(),
                    offre.nomHotel(),
                    offre.libelleChambre(),
                    offre.prixTotal(),
                    offre.devise()
            });
        }

        for (var incident : resultat.incidents()) {
            String fournisseur = incident.agenceId()
                    + (incident.hotelId() == null
                    ? ""
                    : " / " + incident.hotelId());

            incidents.append(
                    fournisseur + " : " + incident.detail() + "\n"
            );
        }

        if (resultat.agencesAyantRepondu() == 0) {
            statut.setText("Aucune agence n'a pu répondre.");
        } else {
            statut.setText(
                    offres.size() + " offre(s) trouvée(s) — "
                            + resultat.agencesAyantRepondu()
                            + " agence(s) ayant répondu."
            );
        }

        if (resultat.incidents().isEmpty()) {
            incidents.setText("Aucun incident.");
        }
    }
    private void preparerReservation() {
        if (!rechercher.isEnabled()) {
            return;
        }

        int ligne = tableau.getSelectedRow();

        if (ligne < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionnez une offre dans le tableau."
            );
            return;
        }

        OffreComparee choix = offres.get(
                tableau.convertRowIndexToModel(ligne)
        );

        JTextField nom = new JTextField(20);
        JTextField prenom = new JTextField(20);

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
        formulaire.add(new JLabel("Nom"));
        formulaire.add(nom);
        formulaire.add(new JLabel("Prénom"));
        formulaire.add(prenom);

        int decision = JOptionPane.showConfirmDialog(
                this,
                formulaire,
                "Réserver pour " + choix.offre().prixTotal()
                        + " " + choix.offre().devise()
                        + " via " + choix.offre().nomAgence(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (decision != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            derniereDemande = reservationService.preparer(
                    choix,
                    nom.getText(),
                    prenom.getText()
            );

            envoyerReservation(derniereDemande);

        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Informations invalides",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void envoyerReservation(
            DemandeReservationComparateur demande
    ) {
        rechercher.setEnabled(false);
        reserver.setEnabled(false);
        rejouer.setEnabled(false);
        statut.setText("Envoi de la demande…");

        new SwingWorker<ResultatReservationComparateur, Void>() {

            @Override
            protected ResultatReservationComparateur doInBackground() {
                return reservationService.envoyer(demande);
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return;
                }

                rechercher.setEnabled(true);
                reserver.setEnabled(true);
                rejouer.setEnabled(true);

                try {
                    ResultatReservationComparateur resultat = get();

                    String message = resultat.nouvelleCreation()
                            ? "Réservation créée."
                            : "Réservation existante retrouvée.";

                    statut.setText(
                            message + " Référence : "
                                    + resultat.reservation().id()
                    );

                    JTextArea details = new JTextArea(
                            message
                                    + "\nAgence : " + resultat.agenceId()
                                    + "\nRéférence : "
                                    + resultat.reservation().id()
                                    + "\nPrix : "
                                    + resultat.reservation().prixTotal()
                                    + " " + resultat.reservation().devise()
                    );

                    details.setEditable(false);

                    JOptionPane.showMessageDialog(
                            FenetreComparateur.this,
                            details,
                            "Réservation",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // Les offres affichées peuvent maintenant être périmées.
                    offres = List.of();
                    modele.setRowCount(0);

                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    statut.setText("Envoi interrompu.");

                } catch (ExecutionException exception) {
                    statut.setText("L'envoi n'a pas pu être confirmé.");

                    JOptionPane.showMessageDialog(
                            FenetreComparateur.this,
                            exception.getCause().getMessage()
                                    + "\nLa demande reste conservée."
                                    + "\nEn cas de réponse perdue, rejouez-la "
                                    + "avec le bouton prévu.",
                            "Échec de la demande",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
    private void consulterReservation() {
        if (!rechercher.isEnabled()) {
            return;
        }

        JTextField agence = new JTextField(
                derniereDemande == null
                        ? "A2"
                        : derniereDemande.agenceId()
        );

        JTextField reference = new JTextField(
                reservationConsultee == null
                        ? ""
                        : reservationConsultee.reservation().id(),
                35
        );

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
        formulaire.add(new JLabel("Agence (A1 ou A2)"));
        formulaire.add(agence);
        formulaire.add(new JLabel("Référence (H1:...)"));
        formulaire.add(reference);

        if (JOptionPane.showConfirmDialog(
                this,
                formulaire,
                "Consulter une réservation",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        ) != JOptionPane.OK_OPTION) {
            return;
        }

        String agenceId = agence.getText().trim();
        String reservationId = reference.getText().trim();

        reservationConsultee = null;

        executerGestion(
                "Consultation en cours…",
                () -> reservationService.consulter(
                        agenceId,
                        reservationId
                ),
                resultat -> {
                    reservationConsultee = resultat;
                    afficherDetailsReservation("Réservation consultée");
                }
        );
    }

    private void modifierReservation() {
        if (!verifierReservationConsultee()) {
            return;
        }

        ResultatReservationComparateur actuelle = reservationConsultee;

        JTextField nom = new JTextField(
                actuelle.reservation().nomClient()
        );

        JTextField prenom = new JTextField(
                actuelle.reservation().prenomClient()
        );

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
        formulaire.add(new JLabel("Nom"));
        formulaire.add(nom);
        formulaire.add(new JLabel("Prénom"));
        formulaire.add(prenom);

        if (JOptionPane.showConfirmDialog(
                this,
                formulaire,
                "Modifier " + actuelle.reservation().id(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        ) != JOptionPane.OK_OPTION) {
            return;
        }

        String nouveauNom = nom.getText().trim();
        String nouveauPrenom = prenom.getText().trim();

        if (nouveauNom.isBlank() || nouveauPrenom.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Le nom et le prénom sont obligatoires."
            );
            return;
        }

        // Une erreur imposera une nouvelle consultation.
        reservationConsultee = null;

        executerGestion(
                "Modification en cours…",
                () -> reservationService.modifier(
                        actuelle.agenceId(),
                        actuelle.reservation().id(),
                        actuelle.etag(),
                        nouveauNom,
                        nouveauPrenom
                ),
                resultat -> {
                    reservationConsultee = resultat;
                    afficherDetailsReservation("Modification effectuée");
                }
        );
    }

    private void annulerReservation() {
        if (!verifierReservationConsultee()) {
            return;
        }

        ResultatReservationComparateur actuelle = reservationConsultee;

        if (JOptionPane.showConfirmDialog(
                this,
                "Annuler la réservation "
                        + actuelle.reservation().id() + " ?",
                "Confirmer l'annulation",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        reservationConsultee = null;

        executerGestion(
                "Annulation et vérification en cours…",
                () -> {
                    reservationService.annuler(
                            actuelle.agenceId(),
                            actuelle.reservation().id()
                    );

                    return reservationService.consulter(
                            actuelle.agenceId(),
                            actuelle.reservation().id()
                    );
                },
                resultat -> {
                    reservationConsultee = resultat;
                    afficherDetailsReservation("État après annulation");

                    offres = List.of();
                    modele.setRowCount(0);
                }
        );
    }

    private boolean verifierReservationConsultee() {
        if (!rechercher.isEnabled()) {
            return false;
        }

        if (reservationConsultee == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Consultez d'abord une réservation."
            );
            return false;
        }

        return true;
    }

    private void afficherDetailsReservation(String titre) {
        var reservation = reservationConsultee.reservation();

        JTextArea details = new JTextArea(
                "Agence : " + reservationConsultee.agenceId()
                        + "\nRéférence : " + reservation.id()
                        + "\nClient : " + reservation.nomClient()
                        + " " + reservation.prenomClient()
                        + "\nPrix : " + reservation.prixTotal()
                        + " " + reservation.devise()
                        + "\nStatut : " + reservation.statut()
        );

        details.setEditable(false);

        statut.setText(titre + " : " + reservation.id());

        JOptionPane.showMessageDialog(
                this,
                details,
                titre,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void executerGestion(
            String message,
            Callable<ResultatReservationComparateur> operation,
            Consumer<ResultatReservationComparateur> succes
    ) {
        rechercher.setEnabled(false);
        reserver.setEnabled(false);
        rejouer.setEnabled(false);
        consulter.setEnabled(false);
        modifier.setEnabled(false);
        annuler.setEnabled(false);

        statut.setText(message);

        new SwingWorker<ResultatReservationComparateur, Void>() {

            @Override
            protected ResultatReservationComparateur doInBackground()
                    throws Exception {
                return operation.call();
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return;
                }

                rechercher.setEnabled(true);
                reserver.setEnabled(true);
                rejouer.setEnabled(true);
                consulter.setEnabled(true);
                modifier.setEnabled(true);
                annuler.setEnabled(true);

                try {
                    succes.accept(get());

                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    statut.setText("Opération interrompue.");

                } catch (ExecutionException exception) {
                    statut.setText("L'opération n'a pas pu être confirmée.");

                    JOptionPane.showMessageDialog(
                            FenetreComparateur.this,
                            exception.getCause().getMessage()
                                    + "\nConsultez de nouveau la réservation "
                                    + "pour vérifier son état.",
                            "Opération impossible",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}