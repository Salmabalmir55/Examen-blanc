package net.salma.exam.commonapi.order;

/**
 * Ligne saisie par l'utilisateur : le prix unitaire et le nom du produit sont lus dans l'inventaire.
 */
public record OrderLineRequestDTO(String productId, int quantity, double discount) {
}
