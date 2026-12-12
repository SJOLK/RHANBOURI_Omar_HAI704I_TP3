package fr.umontpellier.hai704i.agence.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.List;

@Configuration
@EnableConfigurationProperties(HotelsConfiguration.Proprietes.class)
public class HotelsConfiguration {

    @ConfigurationProperties(prefix = "hotels")
    public record Proprietes(
            List<Fournisseur> fournisseurs
    ) {
        public Proprietes {
            if (fournisseurs == null || fournisseurs.isEmpty()) {
                throw new IllegalArgumentException(
                        "Au moins un hôtel doit être configuré."
                );
            }

            fournisseurs = List.copyOf(fournisseurs);

            long identifiantsDistincts = fournisseurs.stream()
                    .map(Fournisseur::identifiant)
                    .distinct()
                    .count();

            if (identifiantsDistincts != fournisseurs.size()) {
                throw new IllegalArgumentException(
                        "Les identifiants des hôtels doivent être uniques."
                );
            }
        }
    }

    public record Fournisseur(
            String identifiant,
            URI url
    ) {
        public Fournisseur {
            if (identifiant == null || identifiant.isBlank()
                    || identifiant.contains(":")) {
                throw new IllegalArgumentException(
                        "L'identifiant d'un hôtel doit être non vide et sans deux-points."
                );
            }

            if (url == null
                    || url.getHost() == null
                    || (!"http".equalsIgnoreCase(url.getScheme())
                    && !"https".equalsIgnoreCase(url.getScheme()))) {
                throw new IllegalArgumentException(
                        "L'adresse d'un hôtel doit être une URL HTTP ou HTTPS valide."
                );
            }
        }
    }
}