package net.salma.exam.orderservice.commands.controllers;

import net.salma.exam.commonapi.EventDTO;
import net.salma.exam.commonapi.customer.CustomerDTO;
import net.salma.exam.commonapi.customer.GetCustomerByIdQuery;
import net.salma.exam.commonapi.inventory.GetProductByIdQuery;
import net.salma.exam.commonapi.inventory.ProductDTO;
import net.salma.exam.commonapi.order.ChangeOrderStatusCommand;
import net.salma.exam.commonapi.order.CreateOrderCommand;
import net.salma.exam.commonapi.order.OrderLineData;
import net.salma.exam.commonapi.order.OrderLineRequestDTO;
import net.salma.exam.commonapi.order.OrderRequestDTO;
import net.salma.exam.commonapi.order.OrderStatusRequestDTO;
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

/**
 * Partie commande des commandes clients. Avant d'envoyer CreateOrderCommand, le contrôleur interroge
 * Customer-Service et Inventory-Service par des requêtes Axon (routées par Axon Server) :
 * le client doit exister, et le nom et le prix unitaire de chaque produit sont lus dans l'inventaire.
 */
@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, QueryGateway queryGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody OrderRequestDTO request) {
        CustomerDTO customer = queryGateway.query(new GetCustomerByIdQuery(request.customerId()),
                ResponseTypes.instanceOf(CustomerDTO.class)).join();
        List<OrderLineRequestDTO> requestedLines = request.lines() == null ? List.of() : request.lines();
        List<OrderLineData> lines = requestedLines.stream().map(this::toLine).toList();
        String deliveryAddress = request.deliveryAddress() == null || request.deliveryAddress().isBlank()
                ? customer.address() : request.deliveryAddress();
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(), customer.id(),
                customer.name(), request.deliveryDate(), deliveryAddress, lines));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @RequestBody OrderStatusRequestDTO request) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, request.status(), request.reason()));
    }

    @GetMapping("/{id}/events")
    public List<EventDTO> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(event -> new EventDTO(event.getSequenceNumber(), event.getPayloadType().getSimpleName(),
                        event.getTimestamp(), event.getPayload()))
                .toList();
    }

    private OrderLineData toLine(OrderLineRequestDTO line) {
        ProductDTO product = queryGateway.query(new GetProductByIdQuery(line.productId()),
                ResponseTypes.instanceOf(ProductDTO.class)).join();
        return new OrderLineData(UUID.randomUUID().toString(), product.id(), product.name(), line.quantity(),
                product.price(), line.discount());
    }
}
