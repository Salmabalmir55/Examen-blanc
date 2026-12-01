package net.salma.exam.customercommandservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie commande de Customer-Service : agrégat event-sourcé et contrôleur d'écriture.
 * Les événements sont stockés dans Axon Server ; aucune base de lecture n'est utilisée ici.
 */
@SpringBootApplication
public class CustomerCommandServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerCommandServiceApplication.class, args);
    }
}
