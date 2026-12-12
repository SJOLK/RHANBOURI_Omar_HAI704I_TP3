package fr.umontpellier.hai704i.comparateur.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.List;

@Configuration
@EnableConfigurationProperties(AgencesConfiguration.Proprietes.class)
public class AgencesConfiguration {

    @ConfigurationProperties(prefix = "agences")
    public record Proprietes(
            List<Fournisseur> fournisseurs,
            int connexionTimeoutMs,
            int lectureTimeoutMs
    ) {
        public Proprietes {
            if (fournisseurs == null || fournisseurs.isEmpty()) {
                throw new IllegalArgumentException(
                        "Au moins une agence doit être configurée."
                );
            }

            fournisseurs = List.copyOf(fournisseurs);

            long nombreIdentifiants = fournisseurs.stream()
                    .map(Fournisseur::identifiant)
                    .distinct()
                    .count();

            if (nombreIdentifiants != fournisseurs.size()) {
                throw new IllegalArgumentException(
                        "Les identifiants des agences doivent être uniques."
                );
            }

            if (connexionTimeoutMs <= 0 || lectureTimeoutMs <= 0) {
                throw new IllegalArgumentException(
                        "Les délais d'attente doivent être strictement positifs."
                );
            }
        }
    }

    public record Fournisseur(
            String identifiant,
            URI url
    ) {
        public Fournisseur {
            if (identifiant == null || identifiant.isBlank()) {
                throw new IllegalArgumentException(
                        "L'identifiant de l'agence est obligatoire."
                );
            }

            if (url == null
                    || url.getHost() == null
                    || (!"http".equalsIgnoreCase(url.getScheme())
                    && !"https".equalsIgnoreCase(url.getScheme()))) {
                throw new IllegalArgumentException(
                        "L'adresse d'une agence doit être une URL HTTP ou HTTPS valide."
                );
            }
        }
    }
}