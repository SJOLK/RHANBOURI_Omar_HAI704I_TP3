package fr.umontpellier.hai704i.hotel.verification;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Profile("hotel-lent")
public class FiltreHotelLent extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest requete,
            HttpServletResponse reponse,
            FilterChain chaine
    ) throws ServletException, IOException {

        try {
            Thread.sleep(5000);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new ServletException(
                    "La simulation de lenteur a été interrompue.",
                    exception
            );
        }

        chaine.doFilter(requete, reponse);
    }
}