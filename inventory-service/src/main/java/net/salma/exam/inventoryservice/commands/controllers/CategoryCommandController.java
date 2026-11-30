package net.salma.exam.inventoryservice.commands.controllers;

import net.salma.exam.commonapi.EventDTO;
import net.salma.exam.commonapi.inventory.CategoryRequestDTO;
import net.salma.exam.commonapi.inventory.CreateCategoryCommand;
import net.salma.exam.commonapi.inventory.UpdateCategoryCommand;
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

@RestController
@RequestMapping("/commands/categories")
public class CategoryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CategoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(), request.name(),
                request.description()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new UpdateCategoryCommand(id, request.name(), request.description()));
    }

    @GetMapping("/{id}/events")
    public List<EventDTO> events(@PathVariable String id) {
        return EventLogSupport.read(eventStore, id);
    }
}
