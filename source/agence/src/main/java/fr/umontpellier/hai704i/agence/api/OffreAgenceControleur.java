package fr.umontpellier.hai704i.agence.api;

import fr.umontpellier.hai704i.agence.api.vue.OffresAgenceVue;
import fr.umontpellier.hai704i.agence.service.OffreAgenceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import fr.umontpellier.hai704i.agence.domaine.ResultatRechercheOffres;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/offres")
public class OffreAgenceControleur {

    private final OffreAgenceService offreService;

    public OffreAgenceControleur(OffreAgenceService offreService) {
        this.offreService = offreService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public OffresAgenceVue rechercher(
            @RequestParam("ville") String ville,

            @RequestParam("dateDebut")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam("dateFin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin,

            @RequestParam("nbPersonnes") int nbPersonnes
    ) {
        ResultatRechercheOffres resultat = offreService.rechercher(
                ville,
                dateDebut,
                dateFin,
                nbPersonnes
        );

        return new OffresAgenceVue(
                resultat.offres(),
                resultat.incidents()
        );
    }
}