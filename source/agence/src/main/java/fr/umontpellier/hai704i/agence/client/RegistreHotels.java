package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.configuration.HotelsConfiguration;
import fr.umontpellier.hai704i.agence.domaine.HotelInconnuException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class RegistreHotels {

    private final Map<String, ClientHotel> clients;
    private final Map<String, URI> adresses;

    public RegistreHotels(
            HotelsConfiguration.Proprietes proprietes,
            RestClient.Builder builder,
            @Value("${agence.identifiant}") String agenceId,
            @Value("${agence.secret}") String agenceSecret,
            @Value("${hotel.connexion-timeout-ms}") int connexionTimeout,
            @Value("${hotel.lecture-timeout-ms}") int lectureTimeout
    ) {
        Map<String, ClientHotel> clientsConstruits =
                new LinkedHashMap<>();

        Map<String, URI> adressesConfigurees =
                new LinkedHashMap<>();

        for (HotelsConfiguration.Fournisseur fournisseur
                : proprietes.fournisseurs()) {

            SimpleClientHttpRequestFactory fabrique =
                    new SimpleClientHttpRequestFactory();

            fabrique.setConnectTimeout(connexionTimeout);
            fabrique.setReadTimeout(lectureTimeout);

            RestClient restClient = builder.clone()
                    .baseUrl(fournisseur.url().toString())
                    .requestFactory(fabrique)
                    .build();

            ClientHotel client = new ClientHotel(
                    restClient,
                    agenceId,
                    agenceSecret
            );

            clientsConstruits.put(fournisseur.identifiant(), client);
            adressesConfigurees.put(
                    fournisseur.identifiant(),
                    fournisseur.url()
            );
        }

        this.clients = Collections.unmodifiableMap(clientsConstruits);
        this.adresses = Collections.unmodifiableMap(adressesConfigurees);
    }

    public Map<String, ClientHotel> tous() {
        return clients;
    }

    public ClientHotel trouver(String hotelId) {
        ClientHotel client = clients.get(hotelId);

        if (client == null) {
            throw new HotelInconnuException(hotelId);
        }

        return client;
    }

    public URI adresse(String hotelId) {
        URI adresse = adresses.get(hotelId);

        if (adresse == null) {
            throw new HotelInconnuException(hotelId);
        }

        return adresse;
    }
}