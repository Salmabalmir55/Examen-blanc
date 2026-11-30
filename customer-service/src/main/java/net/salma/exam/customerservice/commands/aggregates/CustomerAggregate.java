package net.salma.exam.customerservice.commands.aggregates;

import net.salma.exam.commonapi.customer.CreateCustomerCommand;
import net.salma.exam.commonapi.customer.CustomerCreatedEvent;
import net.salma.exam.commonapi.customer.CustomerUpdatedEvent;
import net.salma.exam.commonapi.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.regex.Pattern;

/**
 * Agrégat client (partie commande) : valide les commandes puis émet des événements.
 * Son état est reconstruit en rejouant ses événements depuis Axon Server.
 */
@Aggregate
public class CustomerAggregate {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerAggregate() {
        // requis par Axon pour reconstruire l'agrégat à partir des événements
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerCreatedEvent(command.id(), command.name(), command.address(),
                command.email(), command.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(command.id(), command.name(), command.address(),
                command.email(), command.phone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.id();
        apply(event.name(), event.address(), event.email(), event.phone());
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        apply(event.name(), event.address(), event.email(), event.phone());
    }

    private void apply(String name, String address, String email, String phone) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    private static void validate(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Adresse mail invalide : " + email);
        }
    }
}
