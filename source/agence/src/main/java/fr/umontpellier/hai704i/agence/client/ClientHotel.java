package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.client.dto.OffresHotelDto;
import fr.umontpellier.hai704i.agence.domaine.EchecHotelException;
import fr.umontpellier.hai704i.agence.domaine.NatureEchecHotel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import fr.umontpellier.hai704i.agence.client.dto.CreationReservationHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.ReservationHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.ModificationReservationHotelDto;
import fr.umontpellier.hai704i.agence.client.dto.ReponseReservationHotel;

import java.net.SocketTimeoutException;
import java.time.LocalDate;


public class ClientHotel {

    private final RestClient restClient;
    private final String agenceId;
    private final String agenceSecret;

    public ClientHotel(
            RestClient restClientHotel,
            String agenceId,
            String agenceSecret
    ) {
        this.restClient = restClientHotel;
        this.agenceId = agenceId;
        this.agenceSecret = agenceSecret;
    }

    public ResponseEntity<OffresHotelDto> rechercher(
            String ville,
            LocalDate dateDebut,
            LocalDate dateFin,
            int nbPersonnes
    ) {
        try {
            ResponseEntity<OffresHotelDto> reponse = restClient.get()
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
                    .toEntity(OffresHotelDto.class);

            OffresHotelDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || corps.offres() == null) {
                throw new EchecHotelException(
                        NatureEchecHotel.REPONSE_INVALIDE,
                        "L'hôtel a renvoyé une réponse de recherche inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return reponse;

        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            if (statut == 400 || statut == 422) {
                throw new EchecHotelException(
                        NatureEchecHotel.REFUS_METIER,
                        "L'hôtel a refusé les critères de recherche.",
                        statut,
                        exception
                );
            }

            if (exception.getStatusCode().is5xxServerError()) {
                throw new EchecHotelException(
                        NatureEchecHotel.ERREUR_SERVEUR,
                        "L'hôtel a signalé une erreur serveur.",
                        statut,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.REPONSE_INVALIDE,
                    "L'hôtel a renvoyé un statut HTTP inattendu.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            if (estUnDelaiDepasse(exception)) {
                throw new EchecHotelException(
                        NatureEchecHotel.DELAI_DEPASSE,
                        "Le délai d'attente de l'hôtel a été dépassé.",
                        null,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.INJOIGNABLE,
                    "La communication avec l'hôtel a échoué.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            if (estUnDelaiDepasse(exception)) {
                throw new EchecHotelException(
                        NatureEchecHotel.DELAI_DEPASSE,
                        "Le délai d'attente de l'hôtel a été dépassé.",
                        null,
                        exception
                );
            }
            throw new EchecHotelException(
                    NatureEchecHotel.REPONSE_INVALIDE,
                    "La réponse de l'hôtel ne peut pas être interprétée.",
                    null,
                    exception
            );
        }
    }

    public ReponseReservationHotel reserver(
            String cleIdempotence,
            CreationReservationHotelDto demande
    ) {
        try {
            ResponseEntity<ReservationHotelDto> reponse = restClient.post()
                    .uri("/api/v1/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("X-Agency-Id", agenceId)
                    .header("X-Agency-Secret", agenceSecret)
                    .header("Idempotency-Key", cleIdempotence)
                    .body(demande)
                    .retrieve()
                    .toEntity(ReservationHotelDto.class);

            int statut = reponse.getStatusCode().value();
            ReservationHotelDto corps = reponse.getBody();

            if ((statut != 201 && statut != 200)
                    || corps == null
                    || corps.id() == null
                    || corps.id().isBlank()
                    || reponse.getHeaders().getLocation() == null
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecHotelException(
                        NatureEchecHotel.REPONSE_INVALIDE,
                        "L'hôtel a renvoyé une réponse de réservation inattendue.",
                        statut,
                        null
                );
            }

            return new ReponseReservationHotel(
                    reponse.getBody(),
                    reponse.getStatusCode().value() == 201,
                    reponse.getHeaders().getETag(),
                    reponse.getHeaders().getLocation()
            );
        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            if (statut == 400 || statut == 404
                    || statut == 409 || statut == 422) {
                throw new EchecHotelException(
                        NatureEchecHotel.REFUS_METIER,
                        "L'hôtel a refusé la demande de réservation.",
                        statut,
                        exception
                );
            }

            if (exception.getStatusCode().is5xxServerError()) {
                throw new EchecHotelException(
                        NatureEchecHotel.ERREUR_SERVEUR,
                        "L'hôtel a signalé une erreur serveur.",
                        statut,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.REPONSE_INVALIDE,
                    "L'hôtel a renvoyé un statut HTTP inattendu pour la réservation.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            if (estUnDelaiDepasse(exception)) {
                throw new EchecHotelException(
                        NatureEchecHotel.DELAI_DEPASSE,
                        "Le délai d'attente a été dépassé. "
                                + "Le résultat de la réservation est inconnu.",
                        null,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.INJOIGNABLE,
                    "La communication avec l'hôtel a échoué. "
                            + "Le résultat de la réservation est inconnu.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            if (estUnDelaiDepasse(exception)) {
                throw new EchecHotelException(
                        NatureEchecHotel.DELAI_DEPASSE,
                        "Le délai d'attente a été dépassé. "
                                + "Le résultat de la réservation est inconnu.",
                        null,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.REPONSE_INVALIDE,
                    "La réponse de réservation de l'hôtel ne peut pas être interprétée.",
                    null,
                    exception
            );
        }
    }

    public ReponseReservationHotel consulterReservation(
            String reservationId
    ) {
        try {
            ResponseEntity<ReservationHotelDto> reponse = restClient.get()
                    .uri("/api/v1/reservations/{id}", reservationId)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("X-Agency-Id", agenceId)
                    .header("X-Agency-Secret", agenceSecret)
                    .retrieve()
                    .toEntity(ReservationHotelDto.class);

            ReservationHotelDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || !reservationId.equals(corps.id())
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecHotelException(
                        NatureEchecHotel.REPONSE_INVALIDE,
                        "L'hôtel a renvoyé une réponse de consultation inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return new ReponseReservationHotel(
                    reponse.getBody(),
                    reponse.getStatusCode().value() == 201,
                    reponse.getHeaders().getETag(),
                    reponse.getHeaders().getLocation()
            );

        } catch (RestClientResponseException exception) {
            int statut = exception.getStatusCode().value();

            if (statut == 404 || statut == 403) {
                throw new EchecHotelException(
                        NatureEchecHotel.REFUS_METIER,
                        "L'hôtel a refusé la consultation de la réservation.",
                        statut,
                        exception
                );
            }

            if (exception.getStatusCode().is5xxServerError()) {
                throw new EchecHotelException(
                        NatureEchecHotel.ERREUR_SERVEUR,
                        "L'hôtel a signalé une erreur serveur.",
                        statut,
                        exception
                );
            }

            throw new EchecHotelException(
                    NatureEchecHotel.REPONSE_INVALIDE,
                    "L'hôtel a renvoyé un statut HTTP inattendu.",
                    statut,
                    exception
            );

        } catch (ResourceAccessException exception) {
            throw new EchecHotelException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecHotel.DELAI_DEPASSE
                            : NatureEchecHotel.INJOIGNABLE,
                    "La consultation de la réservation auprès de l'hôtel a échoué.",
                    null,
                    exception
            );

        } catch (RestClientException exception) {
            throw new EchecHotelException(
                    estUnDelaiDepasse(exception)
                            ? NatureEchecHotel.DELAI_DEPASSE
                            : NatureEchecHotel.REPONSE_INVALIDE,
                    "La réponse de consultation de l'hôtel n'a pas pu être obtenue.",
                    null,
                    exception
            );
        }
    }

    public ReponseReservationHotel modifierReservation(
            String reservationId,
            String ifMatch,
            ModificationReservationHotelDto demande
    ) {
        try {
            var requete = restClient.put()
                    .uri("/api/v1/reservations/{id}", reservationId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("X-Agency-Id", agenceId)
                    .header("X-Agency-Secret", agenceSecret);

            if (ifMatch != null) {
                requete.header("If-Match", ifMatch);
            }

            ResponseEntity<ReservationHotelDto> reponse = requete
                    .body(demande)
                    .retrieve()
                    .toEntity(ReservationHotelDto.class);

            ReservationHotelDto corps = reponse.getBody();

            if (reponse.getStatusCode().value() != 200
                    || corps == null
                    || !reservationId.equals(corps.id())
                    || reponse.getHeaders().getETag() == null) {
                throw new EchecHotelException(
                        NatureEchecHotel.REPONSE_INVALIDE,
                        "L'hôtel a renvoyé une réponse de modification inattendue.",
                        reponse.getStatusCode().value(),
                        null
                );
            }

            return new ReponseReservationHotel(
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
                    .header("X-Agency-Id", agenceId)
                    .header("X-Agency-Secret", agenceSecret)
                    .retrieve()
                    .toBodilessEntity();

            if (reponse.getStatusCode().value() != 204) {
                throw new EchecHotelException(
                        NatureEchecHotel.REPONSE_INVALIDE,
                        "L'hôtel a renvoyé une réponse d'annulation inattendue.",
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

    private EchecHotelException traduireRefusGestion(
            RestClientResponseException exception
    ) {
        int statut = exception.getStatusCode().value();

        if (statut == 400 || statut == 403 || statut == 404
                || statut == 409 || statut == 412
                || statut == 422 || statut == 428) {
            return new EchecHotelException(
                    NatureEchecHotel.REFUS_METIER,
                    "L'hôtel a refusé la gestion de la réservation.",
                    statut,
                    exception
            );
        }

        return new EchecHotelException(
                exception.getStatusCode().is5xxServerError()
                        ? NatureEchecHotel.ERREUR_SERVEUR
                        : NatureEchecHotel.REPONSE_INVALIDE,
                "L'hôtel a signalé un échec lors de la gestion de la réservation.",
                statut,
                exception
        );
    }

    private EchecHotelException traduireIncidentGestion(
            RestClientException exception,
            boolean erreurAcces
    ) {
        NatureEchecHotel nature;

        if (estUnDelaiDepasse(exception)) {
            nature = NatureEchecHotel.DELAI_DEPASSE;
        } else {
            nature = erreurAcces
                    ? NatureEchecHotel.INJOIGNABLE
                    : NatureEchecHotel.REPONSE_INVALIDE;
        }

        return new EchecHotelException(
                nature,
                "La réponse de l'hôtel n'a pas pu être obtenue ou interprétée. "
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