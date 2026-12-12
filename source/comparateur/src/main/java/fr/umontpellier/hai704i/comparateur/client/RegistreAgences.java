package fr.umontpellier.hai704i.comparateur.client;

import fr.umontpellier.hai704i.comparateur.configuration.AgencesConfiguration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class RegistreAgences {

    private final Map<String, ClientAgence> clients;

    public RegistreAgences(
            AgencesConfiguration.Proprietes proprietes
    ) {
        Map<String, ClientAgence> clientsConstruits =
                new LinkedHashMap<>();

        for (AgencesConfiguration.Fournisseur fournisseur
                : proprietes.fournisseurs()) {

            SimpleClientHttpRequestFactory fabrique =
                    new SimpleClientHttpRequestFactory();

            fabrique.setConnectTimeout(
                    proprietes.connexionTimeoutMs()
            );

            fabrique.setReadTimeout(
                    proprietes.lectureTimeoutMs()
            );

            RestClient restClient = RestClient.builder()
                    .baseUrl(fournisseur.url().toString())
                    .requestFactory(fabrique)
                    .build();

            clientsConstruits.put(
                    fournisseur.identifiant(),
                    new ClientAgence(restClient)
            );
        }

        this.clients = Collections.unmodifiableMap(clientsConstruits);
    }

    public Map<String, ClientAgence> tous() {
        return clients;
    }

    public ClientAgence trouver(String agenceId) {
        ClientAgence client = clients.get(agenceId);

        if (client == null) {
            throw new IllegalArgumentException(
                    "L'agence " + agenceId + " n'est pas référencée."
            );
        }

        return client;
    }
}