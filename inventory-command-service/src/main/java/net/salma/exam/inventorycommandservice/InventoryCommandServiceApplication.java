package net.salma.exam.inventorycommandservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Partie commande d'Inventory-Service : agrégats catégorie et produit event-sourcés et contrôleurs d'écriture.
 * L'existence d'une catégorie est vérifiée par une requête Axon traitée par la partie requête.
 */
@SpringBootApplication
public class InventoryCommandServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryCommandServiceApplication.class, args);
    }
}
