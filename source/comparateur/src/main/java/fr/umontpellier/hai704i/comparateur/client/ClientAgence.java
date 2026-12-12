package fr.umontpellier.hai704i.comparateur.client;

import fr.umontpellier.hai704i.comparateur.client.dto.OffresAgenceDto;
import fr.umontpellier.hai704i.comparateur.domaine.EchecAgenceException;
import fr.umontpellier.hai704i.comparateur.domaine.NatureEchecAgence;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import fr.umontpellier.hai704i.comparateur.client.dto.CreationReservationAgenceDto;
import fr.umontpellier.hai704i.comparateur.client.dto.ReservationAgenceDto;
import fr.umontpellier.hai704i.comparateur.client.dto.ModificationReservationAgenceDto;

import fr.umontpellier.hai704i.comparateur.client.dto.ReponseReservationAgence;

import java.net.SocketTimeoutException;
import java.time.LocalDate;

public class ClientAgence {

    private final RestClient restClient;

    public ClientAgence(RestClient restClient) {
        this.restClient = restClient;
    }

    public OffresAgenceDto rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    ) {
        try {
            ResponseEntity<OffresAgenceDto> reponse = restClient.get()
                    .uri(constructeur -> constructeur
                            .path("/api/v1/offres")
                            .queryParam("ville", "{ville}")
                            .queryParam("dateDebut", "{dateDebut}")
                            .queryParam("dateFin", "{dateFin}")
                            .queryParam("nbPersonnes", "{nbPersonnes}")
                            .build(
                                    ville,
                                    dateDebut,
                                    dateFin,
                                    nbPersonnes
                            ))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toEntity(OffresAgenceDto.class);

            OffresAgenceDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || corps.offres() == null
                    || corps.incidents() == null) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REPONSE_INVALIDE,
                        "L'agence a renvoyé une réponse de recherche inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return corps;

        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            if (statut == 400 || statut == 422) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REFUS_METIER,
                        "L'agence a refusé les critères de recherche.",
                        statut,
                        exception
                );
            }

            if (exception.getStatusCode().is5xxServerError()) {
                throw new EchecAgenceException(
                        NatureEchecAgence.ERREUR_SERVEUR,
                        "L'agence a signalé une erreur serveur.",
                        statut,
                        exception
                );
            }

            throw new EchecAgenceException(
                    NatureEchecAgence.REPONSE_INVALIDE,
                    "L'agence a renvoyé un statut HTTP inattendu.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.INJOIGNABLE,
                    "La communication avec l'agence a échoué.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.REPONSE_INVALIDE,
                    "La réponse de l'agence n'a pas pu être obtenue ou interprétée.",
                    null,
                    exception
            );
        }
    }
    public ReponseReservationAgence reserver(
            String cleIdempotence,
            CreationReservationAgenceDto demande
    ) {
        try {
            ResponseEntity<ReservationAgenceDto> reponse = restClient.post()
                    .uri("/api/v1/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", cleIdempotence)
                    .body(demande)
                    .retrieve()
                    .toEntity(ReservationAgenceDto.class);

            int statut = reponse.getStatusCode().value();
            ReservationAgenceDto corps = reponse.getBody();

            if ((statut != 201 && statut != 200)
                    || corps == null
                    || corps.id() == null
                    || corps.id().isBlank()
                    || reponse.getHeaders().getLocation() == null
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REPONSE_INVALIDE,
                        "L'agence a renvoyé une réponse de réservation inattendue.",
                        statut,
                        null
                );
            }

            return new ReponseReservationAgence(
                    reponse.getBody(),
                    reponse.getStatusCode().value() == 201,
                    reponse.getHeaders().getETag(),
                    reponse.getHeaders().getLocation()
            );

        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            if (statut == 400 || statut == 403
                    || statut == 404 || statut == 409 || statut == 422) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REFUS_METIER,
                        "L'agence a refusé la demande de réservation.",
                        statut,
                        exception
                );
            }

            if (exception.getStatusCode().is5xxServerError()) {
                throw new EchecAgenceException(
                        NatureEchecAgence.ERREUR_SERVEUR,
                        "L'agence a signalé une erreur serveur. "
                                + "Le résultat de la réservation doit être vérifié.",
                        statut,
                        exception
                );
            }

            throw new EchecAgenceException(
                    NatureEchecAgence.REPONSE_INVALIDE,
                    "L'agence a renvoyé un statut HTTP inattendu.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.INJOIGNABLE,
                    "La communication avec l'agence a échoué. "
                            + "Le résultat de la réservation est inconnu.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.REPONSE_INVALIDE,
                    "La réponse de réservation n'a pas pu être obtenue ou interprétée. "
                            + "Le résultat de la réservation est inconnu.",
                    null,
                    exception
            );
        }
    }

    public ReponseReservationAgence consulterReservation(
            String reservationId
    ) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de réservation est obligatoire."
            );
        }

        try {
            ResponseEntity<ReservationAgenceDto> reponse = restClient.get()
                    .uri("/api/v1/reservations/{id}", reservationId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toEntity(ReservationAgenceDto.class);

            ReservationAgenceDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || !reservationId.equals(corps.id())
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REPONSE_INVALIDE,
                        "L'agence a renvoyé une réponse de consultation inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return new ReponseReservationAgence(
                    reponse.getBody(),
                    reponse.getStatusCode().value() == 201,
                    reponse.getHeaders().getETag(),
                    reponse.getHeaders().getLocation()
            );

        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            NatureEchecAgence nature =
                    exception.getStatusCode().is5xxServerError()
                            ? NatureEchecAgence.ERREUR_SERVEUR
                            : (statut == 400 || statut == 403 || statut == 404)
                            ? NatureEchecAgence.REFUS_METIER
                            : NatureEchecAgence.REPONSE_INVALIDE;

            throw new EchecAgenceException(
                    nature,
                    "La consultation de la réservation a échoué.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.INJOIGNABLE,
                    "La communication avec l'agence a échoué.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            throw new EchecAgenceException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecAgence.DELAI_DEPASSE
                            : NatureEchecAgence.REPONSE_INVALIDE,
                    "La réponse de consultation n'a pas pu être interprétée.",
                    null,
                    exception
            );
        }
    }

    public ReponseReservationAgence modifierReservation(
            String reservationId,
            String ifMatch,
            ModificationReservationAgenceDto demande
    ) {
        try {
            var requete = restClient.put()
                    .uri("/api/v1/reservations/{id}", reservationId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON);

            if (ifMatch != null) {
                requete.header("If-Match", ifMatch);
            }

            ResponseEntity<ReservationAgenceDto> reponse = requete
                    .body(demande)
                    .retrieve()
                    .toEntity(ReservationAgenceDto.class);

            ReservationAgenceDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || !reservationId.equals(corps.id())
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REPONSE_INVALIDE,
                        "L'agence a renvoyé une réponse de modification inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return new ReponseReservationAgence(
                    reponse.getBody(),
                    reponse.getStatusCode().value() == 201,
                    reponse.getHeaders().getETag(),
                    reponse.getHeaders().getLocation()
            );

        } catch (RestClientResponseException exception) {
            throw traduireRefusGestion(exception);

        } catch (ResourceAccessException exception) {
            throw traduireIncidentGestion(exception, true);

        } catch (RestClientException exception) {
            throw traduireIncidentGestion(exception, false);
        }
    }

    public void annulerReservation(String reservationId) {
        try {
            ResponseEntity<Void> reponse = restClient.delete()
                    .uri("/api/v1/reservations/{id}", reservationId)
                    .retrieve()
                    .toBodilessEntity();

            if (reponse.getStatusCode().value() != 204) {
                throw new EchecAgenceException(
                        NatureEchecAgence.REPONSE_INVALIDE,
                        "L'agence a renvoyé une réponse d'annulation inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

        } catch (RestClientResponseException exception) {
            throw traduireRefusGestion(exception);

        } catch (ResourceAccessException exception) {
            throw traduireIncidentGestion(exception, true);

        } catch (RestClientException exception) {
            throw traduireIncidentGestion(exception, false);
        }
    }

    private EchecAgenceException traduireRefusGestion(
            RestClientResponseException exception
    ) {
        int statut = exception.getStatusCode().value();

        if (statut == 400 || statut == 403 || statut == 404
                || statut == 409 || statut == 412
                || statut == 422 || statut == 428) {
            return new EchecAgenceException(
                    NatureEchecAgence.REFUS_METIER,
                    "L'agence a refusé la gestion de la réservation.",
                    statut,
                    exception
            );
        }

        return new EchecAgenceException(
                statut == 504
                        ? NatureEchecAgence.DELAI_DEPASSE
                        : exception.getStatusCode().is5xxServerError()
                        ? NatureEchecAgence.ERREUR_SERVEUR
                        : NatureEchecAgence.REPONSE_INVALIDE,
                "L'agence a signalé un échec lors de la gestion de la réservation.",
                statut,
                exception
        );
    }

    private EchecAgenceException traduireIncidentGestion(
            RestClientException exception,
            boolean erreurAcces
    ) {
        NatureEchecAgence nature;

        if (estUnDelaiDepasse(exception)) {
            nature = NatureEchecAgence.DELAI_DEPASSE;
        } else {
            nature = erreurAcces
                    ? NatureEchecAgence.INJOIGNABLE
                    : NatureEchecAgence.REPONSE_INVALIDE;
        }

        return new EchecAgenceException(
                nature,
                "La réponse de l'agence n'a pas pu être obtenue ou interprétée. "
                        + "Consultez la réservation pour vérifier son état.",
                null,
                exception
        );
    }

    private boolean estUnDelaiDepasse(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof SocketTimeoutException) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }
}