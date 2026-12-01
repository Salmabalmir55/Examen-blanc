package net.salma.exam.ordercommandservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie commande d'Order-Service : agrégat commande event-sourcé, contrôleur d'écriture et saga
 * de réservation du stock. La base MySQL de cette application ne contient que l'état des sagas
 * et les jetons de suivi d'Axon, jamais le modèle de lecture.
 */
@SpringBootApplication
public class OrderCommandServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderCommandServiceApplication.class, args);
    }
}
