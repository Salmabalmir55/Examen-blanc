package net.salma.exam.customerqueryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie requête de Customer-Service : projection MySQL alimentée par les événements d'Axon Server
 * et gestionnaire de requêtes. Application indépendante de la partie commande.
 */
@SpringBootApplication
public class CustomerQueryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerQueryServiceApplication.class, args);
    }
}
