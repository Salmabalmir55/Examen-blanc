package net.salma.exam.commonapi.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Sortie de stock réservée pour une commande.
 */
public record DecreaseProductStockCommand(@TargetAggregateIdentifier String id, int quantity, String orderId) {
}
