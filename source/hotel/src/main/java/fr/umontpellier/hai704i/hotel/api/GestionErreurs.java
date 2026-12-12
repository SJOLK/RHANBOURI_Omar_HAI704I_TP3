package fr.umontpellier.hai704i.hotel.api;

import fr.umontpellier.hai704i.hotel.domaine.OffreIntrouvableException;
import fr.umontpellier.hai704i.hotel.domaine.PhotoIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.net.URI;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import fr.umontpellier.hai704i.hotel.domaine.AuthentificationRefuseeException;
import fr.umontpellier.hai704i.hotel.domaine.ConflitDemandeException;
import fr.umontpellier.hai704i.hotel.domaine.OffreIndisponibleException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import fr.umontpellier.hai704i.hotel.domaine.ReservationIntrouvableException;
import fr.umontpellier.hai704i.hotel.domaine.AccesReservationRefuseException;
import fr.umontpellier.hai704i.hotel.domaine.PreconditionRequiseException;
import fr.umontpellier.hai704i.hotel.domaine.VersionReservationDepasseeException;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(OffreIntrouvableException.class)
    public ProblemDetail gererOffreIntrouvable(
            OffreIntrouvableException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:offre-introuvable"));

        return probleme;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail gererDonneesInvalides(
            IllegalArgumentException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.valueOf(422),
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:donnees-invalides"));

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

        probleme.setType(URI.create("urn:probleme:parametre-mal-forme"));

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

        probleme.setType(URI.create("urn:probleme:parametre-absent"));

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

        probleme.setType(URI.create("urn:probleme:methode-interdite"));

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
                "Le format demandé dans Accept n'est pas disponible "
                        + "pour cette ressource."
        );

        probleme.setType(URI.create("urn:probleme:format-non-accepte"));

        HttpHeaders entetes = new HttpHeaders();
        entetes.putAll(exception.getHeaders());
        entetes.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        return new ResponseEntity<>(
                probleme,
                entetes,
                HttpStatus.NOT_ACCEPTABLE
        );
    }
    @ExceptionHandler(PhotoIntrouvableException.class)
    public ProblemDetail gererPhotoIntrouvable(
            PhotoIntrouvableException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:photo-introuvable"));

        return probleme;
    }
    @ExceptionHandler(AuthentificationRefuseeException.class)
    public ResponseEntity<ProblemDetail> gererAuthentificationRefusee(
            AuthentificationRefuseeException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );

        probleme.setType(
                URI.create("urn:probleme:authentification-refusee")
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(
                        HttpHeaders.WWW_AUTHENTICATE,
                        "Agency realm=\"hotel\""
                )
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(probleme);
    }
    @ExceptionHandler(ConflitDemandeException.class)
    public ProblemDetail gererConflitDemande(
            ConflitDemandeException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:conflit-idempotence"));

        return probleme;
    }

    @ExceptionHandler(OffreIndisponibleException.class)
    public ProblemDetail gererOffreIndisponible(
            OffreIndisponibleException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:offre-indisponible"));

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

        probleme.setType(URI.create("urn:probleme:type-contenu-non-supporte"));

        HttpHeaders entetes = new HttpHeaders();
        entetes.putAll(exception.getHeaders());
        entetes.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        return new ResponseEntity<>(
                probleme,
                entetes,
                HttpStatus.UNSUPPORTED_MEDIA_TYPE
        );
    }
    @ExceptionHandler(ReservationIntrouvableException.class)
    public ProblemDetail gererReservationIntrouvable(
            ReservationIntrouvableException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:reservation-introuvable"));

        return probleme;
    }

    @ExceptionHandler(AccesReservationRefuseException.class)
    public ProblemDetail gererAccesReservationRefuse(
            AccesReservationRefuseException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:acces-reservation-refuse"));

        return probleme;
    }
    @ExceptionHandler(PreconditionRequiseException.class)
    public ProblemDetail gererPreconditionRequise(
            PreconditionRequiseException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.PRECONDITION_REQUIRED,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:precondition-requise"));

        return probleme;
    }

    @ExceptionHandler(VersionReservationDepasseeException.class)
    public ProblemDetail gererVersionDepassee(
            VersionReservationDepasseeException exception
    ) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.PRECONDITION_FAILED,
                exception.getMessage()
        );

        probleme.setType(URI.create("urn:probleme:version-depassee"));

        return probleme;
    }
}