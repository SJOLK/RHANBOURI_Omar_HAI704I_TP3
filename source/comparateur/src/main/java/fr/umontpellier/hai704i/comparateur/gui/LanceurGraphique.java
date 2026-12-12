package fr.umontpellier.hai704i.comparateur.gui;

import fr.umontpellier.hai704i.comparateur.service.ComparaisonService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import fr.umontpellier.hai704i.comparateur.service.ReservationComparateurService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;

@Component
@Profile("gui & !cli")
public class LanceurGraphique implements CommandLineRunner {

    private final ComparaisonService comparaisonService;
    private final ReservationComparateurService reservationService;

    public LanceurGraphique(
            ComparaisonService comparaisonService,
            ReservationComparateurService reservationService
    ) {
        this.comparaisonService = comparaisonService;
        this.reservationService = reservationService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException(
                    "Une session graphique est nécessaire."
            );
        }

        CountDownLatch fermeture = new CountDownLatch(1);

        SwingUtilities.invokeAndWait(() -> {
            FenetreComparateur fenetre = new FenetreComparateur(
                    comparaisonService,
                    reservationService
            );

            fenetre.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent evenement) {
                    fermeture.countDown();
                }
            });

            fenetre.setVisible(true);
        });

        fermeture.await();
    }
}