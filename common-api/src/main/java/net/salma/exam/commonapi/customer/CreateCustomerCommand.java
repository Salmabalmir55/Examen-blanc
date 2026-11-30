package net.salma.exam.commonapi.customer;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateCustomerCommand(@TargetAggregateIdentifier String id, String name, String address,
                                    String email, String phone) {
}
