package fr.umontpellier.hai704i.comparateur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ComparateurApplication {

	public static void main(String[] args) {
		SpringApplication application =
				new SpringApplication(ComparateurApplication.class);

		application.setWebApplicationType(
				org.springframework.boot.WebApplicationType.NONE
		);
		application.setHeadless(false);

		try (ConfigurableApplicationContext contexte = application.run(args)) {
			// Les CommandLineRunner s'executent pendant application.run().
			// Le contexte est ferme a leur retour.
		}
	}
}