package fr.umontpellier.hai704i.hotel.api;

import fr.umontpellier.hai704i.hotel.api.vue.OffreVue;
import fr.umontpellier.hai704i.hotel.api.vue.OffresVue;
import fr.umontpellier.hai704i.hotel.domaine.PhotoIntrouvableException;
import fr.umontpellier.hai704i.hotel.service.OffreService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import fr.umontpellier.hai704i.hotel.domaine.Offre;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

import java.time.LocalDate;
import java.util.List;

import fr.umontpellier.hai704i.hotel.domaine.OffreIntrouvableException;

@RestController
@RequestMapping("/api/v1/offres")
public class OffreControleur {

    private final OffreService offreService;

    public OffreControleur(OffreService offreService) {
        this.offreService = offreService;
    }

    @GetMapping
    public OffresVue rechercher(
            @RequestParam("ville") String ville,
            @RequestParam("dateDebut")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,
            @RequestParam("dateFin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin,
            @RequestParam("nbPersonnes") int nbPersonnes
    ) {
        List<OffreVue> offres = offreService
                .rechercher(ville, dateDebut, dateFin, nbPersonnes)
                .stream()
                .map(OffreVue::depuis)
                .toList();

        return new OffresVue(offres);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OffreVue> trouverParId(
            @PathVariable("id") String id
    ) {
        Offre offre = offreService.trouverParId(id)
                .orElseThrow(() -> new OffreIntrouvableException(id));

        return ResponseEntity.ok(OffreVue.depuis(offre));
    }
    @GetMapping(
            value = "/{id}/photo",
            produces = MediaType.IMAGE_JPEG_VALUE
    )
    public ResponseEntity<byte[]> consulterPhoto(
            @PathVariable("id") String id
    ) throws IOException, NoSuchAlgorithmException {

        Offre offre = offreService.trouverParId(id)
                .orElseThrow(() -> new OffreIntrouvableException(id));

        ClassPathResource fichier = new ClassPathResource(
                offre.photoNom()
        );

        System.out.println(
                "Photo recherchée : [" + fichier.getPath()
                        + "] — présente : " + fichier.exists()
        );

        if (!fichier.exists()) {
            throw new PhotoIntrouvableException(id);
        }

        byte[] contenu;

        try (InputStream flux = fichier.getInputStream()) {
            contenu = flux.readAllBytes();
        }

        byte[] empreinte = MessageDigest.getInstance("SHA-256")
                .digest(contenu);

        String etag = "\"" + HexFormat.of().formatHex(empreinte) + "\"";

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .contentLength(contenu.length)
                .eTag(etag)
                .body(contenu);
    }
}