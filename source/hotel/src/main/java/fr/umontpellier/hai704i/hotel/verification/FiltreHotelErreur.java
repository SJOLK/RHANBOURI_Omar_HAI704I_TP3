package fr.umontpellier.hai704i.hotel.verification;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@Profile("hotel-erreur")
public class FiltreHotelErreur extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest requete,
            HttpServletResponse reponse,
            FilterChain chaine
    ) throws ServletException, IOException {

        reponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        reponse.setContentType(
                MediaType.APPLICATION_PROBLEM_JSON_VALUE
        );
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());

        reponse.getWriter().write("""
                {
                  "type": "urn:probleme:erreur-simulee",
                  "title": "Internal Server Error",
                  "status": 500,
                  "detail": "Erreur serveur simulée pour vérifier le client."
                }
                """);
    }
}