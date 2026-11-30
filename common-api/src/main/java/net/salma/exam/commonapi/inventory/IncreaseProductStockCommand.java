package net.salma.exam.commonapi.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Entrée en stock : réapprovisionnement (orderId nul) ou restitution du stock d'une commande abandonnée.
 */
public record IncreaseProductStockCommand(@TargetAggregateIdentifier String id, int quantity, String orderId) {
}
