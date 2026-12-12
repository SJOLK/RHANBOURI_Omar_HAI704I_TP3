package fr.umontpellier.hai704i.agence.api;

import fr.umontpellier.hai704i.agence.api.vue.CreationReservationAgenceRequete;
import fr.umontpellier.hai704i.agence.domaine.ReservationAgence;
import fr.umontpellier.hai704i.agence.domaine.ResultatReservationAgence;
import fr.umontpellier.hai704i.agence.service.ReservationAgenceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import fr.umontpellier.hai704i.agence.domaine.ResultatConsultationReservationAgence;
import fr.umontpellier.hai704i.agence.api.vue.ModificationReservationAgenceRequete;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationAgenceControleur {

    private final ReservationAgenceService reservationService;

    public ReservationAgenceControleur(
            ReservationAgenceService reservationService
    ) {
        this.reservationService = reservationService;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationAgence> reserver(
            @RequestHeader("Idempotency-Key") String cleIdempotence,
            @RequestBody CreationReservationAgenceRequete requete
    ) {
        ResultatReservationAgence resultat = reservationService.reserver(
                cleIdempotence,
                requete.offreId(),
                requete.nomClient(),
                requete.prenomClient()
        );

        HttpStatus statut = resultat.nouvelleCreation()
                ? HttpStatus.CREATED
                : HttpStatus.OK;

        URI emplacement = URI.create(
                "/api/v1/reservations/"
                        + resultat.reservation().id()
        );

        return ResponseEntity.status(statut)
                .location(emplacement)
                .eTag(resultat.etag())
                .body(resultat.reservation());
    }
    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationAgence> consulter(
            @PathVariable("id") String id
    ) {
        ResultatConsultationReservationAgence resultat =
                reservationService.consulter(id);

        return ResponseEntity.ok()
                .eTag(resultat.etag())
                .body(resultat.reservation());
    }
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationAgence> modifier(
            @PathVariable("id") String id,
            @RequestHeader(
                    name = "If-Match",
                    required = false
            ) String ifMatch,
            @RequestBody ModificationReservationAgenceRequete requete
    ) {
        ResultatConsultationReservationAgence resultat =
                reservationService.modifier(
                        id,
                        ifMatch,
                        requete.nomClient(),
                        requete.prenomClient()
                );

        return ResponseEntity.ok()
                .eTag(resultat.etag())
                .body(resultat.reservation());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> annuler(
            @PathVariable("id") String id
    ) {
        reservationService.annuler(id);

        return ResponseEntity.noContent().build();
    }
}