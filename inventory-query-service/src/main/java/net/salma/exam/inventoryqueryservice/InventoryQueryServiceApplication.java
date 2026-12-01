package net.salma.exam.inventoryqueryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie requête d'Inventory-Service : projection MySQL des catégories et des produits
 * et gestionnaire de requêtes (aussi utilisé par Order-Service via Axon Server).
 */
@SpringBootApplication
public class InventoryQueryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryQueryServiceApplication.class, args);
    }
}
