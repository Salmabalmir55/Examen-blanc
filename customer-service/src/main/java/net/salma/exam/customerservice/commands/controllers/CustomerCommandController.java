package net.salma.exam.customerservice.commands.controllers;

import net.salma.exam.commonapi.EventDTO;
import net.salma.exam.commonapi.customer.CreateCustomerCommand;
import net.salma.exam.commonapi.customer.CustomerRequestDTO;
import net.salma.exam.commonapi.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Partie commande : chaque requête d'écriture devient une commande envoyée sur le bus de commandes.
 */
@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(UUID.randomUUID().toString(), request.name(),
                request.address(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(id, request.name(), request.address(),
                request.email(), request.phone()));
    }

    /** Journal des événements d'un client : la source de vérité de l'Event Sourcing. */
    @GetMapping("/{id}/events")
    public List<EventDTO> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(event -> new EventDTO(event.getSequenceNumber(), event.getPayloadType().getSimpleName(),
                        event.getTimestamp(), event.getPayload()))
                .toList();
    }
}
