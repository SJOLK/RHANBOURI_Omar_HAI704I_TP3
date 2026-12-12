package fr.umontpellier.hai704i.hotel.service;

import fr.umontpellier.hai704i.hotel.domaine.AuthentificationRefuseeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthentificationAgenceService {

    private final Map<String, String> secretsParAgence;

    public AuthentificationAgenceService(
            @Value("${hotel.agences.agence1.secret}") String secretAgence1,
            @Value("${hotel.agences.agence2.secret}") String secretAgence2
    ) {
        this.secretsParAgence = Map.of(
                "AGENCE1", secretAgence1,
                "AGENCE2", secretAgence2
        );
    }

    public void verifier(String agenceId, String secret) {
        if (agenceId == null || secret == null || secret.isBlank()) {
            throw new AuthentificationRefuseeException();
        }

        String secretAttendu = secretsParAgence.get(agenceId);

        if (secretAttendu == null
                || secretAttendu.isBlank()
                || !secretAttendu.equals(secret)) {
            throw new AuthentificationRefuseeException();
        }
    }
}