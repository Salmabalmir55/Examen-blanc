package net.salma.exam.orderqueryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie requête d'Order-Service : projection MySQL des commandes et de leurs lignes,
 * gestionnaire de requêtes et publication des commandes créées sur Kafka.
 */
@SpringBootApplication
public class OrderQueryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderQueryServiceApplication.class, args);
    }
}
