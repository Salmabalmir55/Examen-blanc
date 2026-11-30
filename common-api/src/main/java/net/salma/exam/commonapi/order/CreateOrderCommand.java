package net.salma.exam.commonapi.order;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;
import java.util.List;

public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, String customerName,
                                 LocalDate deliveryDate, String deliveryAddress, List<OrderLineData> lines) {
}
