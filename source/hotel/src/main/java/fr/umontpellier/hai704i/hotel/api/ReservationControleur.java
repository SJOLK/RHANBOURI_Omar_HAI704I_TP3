package fr.umontpellier.hai704i.hotel.api;

import fr.umontpellier.hai704i.hotel.api.vue.CreationReservationRequete;
import fr.umontpellier.hai704i.hotel.api.vue.ReservationVue;
import fr.umontpellier.hai704i.hotel.domaine.Reservation;
import fr.umontpellier.hai704i.hotel.domaine.ResultatCreationReservation;
import fr.umontpellier.hai704i.hotel.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import fr.umontpellier.hai704i.hotel.api.vue.ModificationReservationRequete;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.DeleteMapping;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationControleur {

    private final ReservationService reservationService;

    public ReservationControleur(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationVue> creer(
            @RequestHeader(
                    name = "X-Agency-Id",
                    required = false
            ) String agenceId,

            @RequestHeader(
                    name = "X-Agency-Secret",
                    required = false
            ) String secret,

            @RequestHeader("Idempotency-Key") String cleIdempotence,

            @RequestBody CreationReservationRequete requete
    ) {
        ResultatCreationReservation resultat = reservationService.creer(
                agenceId,
                secret,
                cleIdempotence,
                requete.offreId(),
                requete.nomClient(),
                requete.prenomClient()
        );

        Reservation reservation = resultat.reservation();

        HttpStatus statut = resultat.nouvelleCreation()
                ? HttpStatus.CREATED
                : HttpStatus.OK;

        URI emplacement = URI.create(
                "/api/v1/reservations/" + reservation.id()
        );

        String etag = "\"" + reservation.version() + "\"";

        return ResponseEntity.status(statut)
                .location(emplacement)
                .eTag(etag)
                .body(ReservationVue.depuis(reservation));
    }
    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationVue> consulter(
            @PathVariable("id") String id,

            @RequestHeader(
                    name = "X-Agency-Id",
                    required = false
            ) String agenceId,

            @RequestHeader(
                    name = "X-Agency-Secret",
                    required = false
            ) String secret
    ) {
        Reservation reservation = reservationService.consulter(
                agenceId,
                secret,
                id
        );

        String etag = "\"" + reservation.version() + "\"";

        return ResponseEntity.ok()
                .eTag(etag)
                .body(ReservationVue.depuis(reservation));
    }
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReservationVue> modifierClient(
            @PathVariable("id") String id,

            @RequestHeader(
                    name = "X-Agency-Id",
                    required = false
            ) String agenceId,

            @RequestHeader(
                    name = "X-Agency-Secret",
                    required = false
            ) String secret,

            @RequestHeader(
                    name = "If-Match",
                    required = false
            ) String ifMatch,

            @RequestBody ModificationReservationRequete requete
    ) {
        Reservation reservation = reservationService.modifierClient(
                agenceId,
                secret,
                id,
                ifMatch,
                requete.nomClient(),
                requete.prenomClient()
        );

        String etag = "\"" + reservation.version() + "\"";

        return ResponseEntity.ok()
                .eTag(etag)
                .body(ReservationVue.depuis(reservation));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> annuler(
            @PathVariable("id") String id,

            @RequestHeader(
                    name = "X-Agency-Id",
                    required = false
            ) String agenceId,

            @RequestHeader(
                    name = "X-Agency-Secret",
                    required = false
            ) String secret
    ) {
        reservationService.annuler(agenceId, secret, id);

        return ResponseEntity.noContent().build();
    }
}