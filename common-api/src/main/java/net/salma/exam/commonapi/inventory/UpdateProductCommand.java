package net.salma.exam.commonapi.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                   String categoryId) {
}
