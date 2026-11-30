package net.salma.exam.commonapi.order;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status, String reason) {
}
