package fr.umontpellier.hai704i.agence.domaine;

import java.math.BigDecimal;

public record ReservationAgence(
        String id,
        String offreId,
        String nomAgence,
        String nomClient,
        String prenomClient,
        BigDecimal prixTotal,
        String devise,
        String statut
) {
}
