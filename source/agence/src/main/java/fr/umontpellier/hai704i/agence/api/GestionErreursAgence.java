package fr.umontpellier.hai704i.agence.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import fr.umontpellier.hai704i.agence.domaine.EchecHotelException;
import fr.umontpellier.hai704i.agence.domaine.NatureEchecHotel;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import fr.umontpellier.hai704i.agence.domaine.HotelInconnuException;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import fr.umontpellier.hai704i.agence.domaine.TousHotelsIndisponiblesException;

import java.net.URI;

@RestControllerAdvice
public class GestionErreursAgence {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail gererDonneesInvalides(
            IllegalArgumentException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.valueOf(422),
                exception.getMessage()
        );

        probleme.setType(
                URI.create("urn:probleme:donnees-invalides")
        );

        return probleme;
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail gererParametreAbsent(
            MissingServletRequestParameterException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Le paramètre " + exception.getParameterName()
                        + " est obligatoire."
        );

        probleme.setType(
                URI.create("urn:probleme:parametre-absent")
        );

        return probleme;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail gererParametreMalForme(
            MethodArgumentTypeMismatchException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Le paramètre " + exception.getName()
                        + " possède un format invalide."
        );

        probleme.setType(
                URI.create("urn:probleme:parametre-mal-forme")
        );

        return probleme;
    }
    @ExceptionHandler(EchecHotelException.class)
    public ProblemDetail gererEchecHotel(
            EchecHotelException exception
    ) {
        HttpStatus statut;
        String type;

        Integer statutHotel = exception.getStatutDistant();

        if (exception.getNature() == NatureEchecHotel.REFUS_METIER
                && statutHotel != null
                && (statutHotel == 400
                || statutHotel == 403
                || statutHotel == 404
                || statutHotel == 409
                || statutHotel == 412
                || statutHotel == 422
                || statutHotel == 428)) {

            statut = HttpStatus.valueOf(statutHotel);
            type = "urn:probleme:refus-hotel";

        } else if (exception.getNature() == NatureEchecHotel.DELAI_DEPASSE) {
            statut = HttpStatus.GATEWAY_TIMEOUT;
            type = "urn:probleme:delai-hotel-depasse";

        } else {
            statut = HttpStatus.BAD_GATEWAY;
            type = "urn:probleme:echec-hotel";
        }

        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                statut,
                exception.getMessage()
        );

        probleme.setType(URI.create(type));
        probleme.setProperty("nature", exception.getNature().name());

        if (statutHotel != null) {
            probleme.setProperty("statutHotel", statutHotel);
        }

        return probleme;
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> gererMethodeInterdite(
            HttpRequestMethodNotSupportedException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.METHOD_NOT_ALLOWED,
                "La méthode " + exception.getMethod()
                        + " n'est pas autorisée sur cette ressource."
        );

        probleme.setType(
                URI.create("urn:probleme:methode-interdite")
        );

        HttpHeaders entetes = new HttpHeaders();
        entetes.putAll(exception.getHeaders());
        entetes.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        return new ResponseEntity<>(
                probleme,
                entetes,
                HttpStatus.METHOD_NOT_ALLOWED
        );
    }
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ProblemDetail> gererFormatNonAccepte(
            HttpMediaTypeNotAcceptableException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_ACCEPTABLE,
                "Le format demandé dans Accept n'est pas disponible pour cette ressource."
        );

        probleme.setType(
                URI.create("urn:probleme:format-non-accepte")
        );

        HttpHeaders entetes = new HttpHeaders();
        entetes.putAll(exception.getHeaders());
        entetes.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        return new ResponseEntity<>(
                probleme,
                entetes,
                HttpStatus.NOT_ACCEPTABLE
        );
    }
    @ExceptionHandler(HotelInconnuException.class)
    public ProblemDetail gererHotelInconnu(
            HotelInconnuException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:hotel-inconnu"));

        return probleme;
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail gererCorpsIllisible(
            HttpMessageNotReadableException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Le corps de la requête est absent ou ne correspond pas au JSON attendu."
        );

        probleme.setType(URI.create("urn:probleme:corps-illisible"));

        return probleme;
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail gererEnteteAbsent(
            MissingRequestHeaderException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "L'en-tête " + exception.getHeaderName() + " est obligatoire."
        );

        probleme.setType(URI.create("urn:probleme:entete-absent"));

        return probleme;
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> gererTypeContenuNonSupporte(
            HttpMediaTypeNotSupportedException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Le type de contenu envoyé n'est pas accepté. Utilisez application/json."
        );

        probleme.setType(
                URI.create("urn:probleme:type-contenu-non-supporte")
        );

        HttpHeaders entetes = new HttpHeaders();
        entetes.putAll(exception.getHeaders());
        entetes.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        return new ResponseEntity<>(
                probleme,
                entetes,
                HttpStatus.UNSUPPORTED_MEDIA_TYPE
        );
    }
    @ExceptionHandler(TousHotelsIndisponiblesException.class)
    public ProblemDetail gererTousHotelsIndisponibles(
            TousHotelsIndisponiblesException exception
    ) {
        boolean uniquementDesTimeouts = !exception.getIncidents().isEmpty()
                && exception.getIncidents().stream()
                .allMatch(incident ->
                        incident.nature() == NatureEchecHotel.DELAI_DEPASSE
                );

        HttpStatus statut = uniquementDesTimeouts
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.BAD_GATEWAY;

        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                statut,
                exception.getMessage()
        );

        probleme.setType(
                URI.create("urn:probleme:tous-hotels-indisponibles")
        );

        probleme.setProperty("incidents", exception.getIncidents());

        return probleme;
    }
}