package net.salma.exam.customerservice.queries.handlers;

import lombok.extern.slf4j.Slf4j;
import net.salma.exam.commonapi.customer.CustomerCreatedEvent;
import net.salma.exam.commonapi.customer.CustomerUpdatedEvent;
import net.salma.exam.customerservice.queries.entities.Customer;
import net.salma.exam.customerservice.queries.repositories.CustomerRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Projection : écoute les événements du client et met à jour le modèle de lecture.
 */
@Component
@ProcessingGroup("customer-projection")
@Transactional
@Slf4j
public class CustomerProjection {

    private final CustomerRepository customerRepository;

    public CustomerProjection(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Projection : client créé {}", event.id());
        customerRepository.save(new Customer(event.id(), event.name(), event.address(), event.email(),
                event.phone()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        customerRepository.findById(event.id()).ifPresent(customer -> {
            customer.setName(event.name());
            customer.setAddress(event.address());
            customer.setEmail(event.email());
            customer.setPhone(event.phone());
        });
    }

    @ResetHandler
    public void reset() {
        customerRepository.deleteAll();
    }
}
