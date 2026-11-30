package net.salma.exam.inventoryservice.commands.controllers;

import net.salma.exam.commonapi.EventDTO;
import net.salma.exam.commonapi.inventory.CategoryDTO;
import net.salma.exam.commonapi.inventory.ChangeProductStateCommand;
import net.salma.exam.commonapi.inventory.CreateProductCommand;
import net.salma.exam.commonapi.inventory.GetCategoryByIdQuery;
import net.salma.exam.commonapi.inventory.IncreaseProductStockCommand;
import net.salma.exam.commonapi.inventory.ProductRequestDTO;
import net.salma.exam.commonapi.inventory.ProductStateRequestDTO;
import net.salma.exam.commonapi.inventory.StockRequestDTO;
import net.salma.exam.commonapi.inventory.UpdateProductCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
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
@RequestMapping("/commands/products")
public class ProductCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public ProductCommandController(CommandGateway commandGateway, QueryGateway queryGateway,
                                    EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    /** La catégorie doit exister (vérifiée dans le modèle de lecture) avant de créer le produit. */
    @PostMapping
    public CompletableFuture<String> create(@RequestBody ProductRequestDTO request) {
        return checkCategory(request.categoryId())
                .thenCompose(category -> commandGateway.send(new CreateProductCommand(
                        UUID.randomUUID().toString(), request.name(), request.price(), request.quantity(),
                        request.categoryId())));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody ProductRequestDTO request) {
        return checkCategory(request.categoryId())
                .thenCompose(category -> commandGateway.send(new UpdateProductCommand(id, request.name(),
                        request.price(), request.categoryId())));
    }

    @PostMapping("/{id}/stock")
    public CompletableFuture<Void> addStock(@PathVariable String id, @RequestBody StockRequestDTO request) {
        return commandGateway.send(new IncreaseProductStockCommand(id, request.quantity(), null));
    }

    @PutMapping("/{id}/state")
    public CompletableFuture<Void> changeState(@PathVariable String id, @RequestBody ProductStateRequestDTO request) {
        return commandGateway.send(new ChangeProductStateCommand(id, request.state()));
    }

    @GetMapping("/{id}/events")
    public List<EventDTO> events(@PathVariable String id) {
        return EventLogSupport.read(eventStore, id);
    }

    private CompletableFuture<CategoryDTO> checkCategory(String categoryId) {
        return queryGateway.query(new GetCategoryByIdQuery(categoryId), ResponseTypes.instanceOf(CategoryDTO.class));
    }
}
