package net.salma.exam.commonapi.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeProductStateCommand(@TargetAggregateIdentifier String id, ProductState state) {
}
