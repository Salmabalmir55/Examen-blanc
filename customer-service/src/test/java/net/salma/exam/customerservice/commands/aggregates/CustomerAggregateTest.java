package net.salma.exam.customerservice.commands.aggregates;

import net.salma.exam.commonapi.customer.CreateCustomerCommand;
import net.salma.exam.commonapi.customer.CustomerCreatedEvent;
import net.salma.exam.commonapi.customer.CustomerUpdatedEvent;
import net.salma.exam.commonapi.customer.UpdateCustomerCommand;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerAggregateTest {

    private FixtureConfiguration<CustomerAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CustomerAggregate.class);
    }

    @Test
    void creerUnClientEmetCustomerCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("C1", "Salma", "Casablanca", "salma@mail.com", "0600000000"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CustomerCreatedEvent("C1", "Salma", "Casablanca", "salma@mail.com", "0600000000"));
    }

    @Test
    void emailInvalideEstRefuse() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("C1", "Salma", "Casablanca", "pas-un-mail", "0600000000"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void modifierUnClientEmetCustomerUpdatedEvent() {
        fixture.given(new CustomerCreatedEvent("C1", "Salma", "Casablanca", "salma@mail.com", "0600000000"))
                .when(new UpdateCustomerCommand("C1", "Salma B.", "Rabat", "salma@mail.com", "0611111111"))
                .expectEvents(new CustomerUpdatedEvent("C1", "Salma B.", "Rabat", "salma@mail.com", "0611111111"));
    }
}
