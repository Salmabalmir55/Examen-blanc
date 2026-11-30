package net.salma.exam.commonapi.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateCategoryCommand(@TargetAggregateIdentifier String id, String name, String description) {
}
