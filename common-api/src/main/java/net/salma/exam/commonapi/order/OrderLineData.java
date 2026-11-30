package net.salma.exam.commonapi.order;

/**
 * Ligne de commande : produit, quantité, prix unitaire et remise en pourcentage (0 à 100).
 */
public record OrderLineData(String id, String productId, String productName, int quantity, double unitPrice,
                            double discount) {

    public double amount() {
        return quantity * unitPrice * (1 - discount / 100.0);
    }
}
