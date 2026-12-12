package fr.umontpellier.hai704i.comparateur.domaine;

import fr.umontpellier.hai704i.comparateur.client.dto.OffreAgenceDto;

public record OffreComparee(
        String agenceId,
        OffreAgenceDto offre
) {
}