package net.salma.exam.orderservice.commands.aggregates;

import net.salma.exam.commonapi.order.ChangeOrderStatusCommand;
import net.salma.exam.commonapi.order.CreateOrderCommand;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import net.salma.exam.commonapi.order.OrderLineData;
import net.salma.exam.commonapi.order.OrderStatus;
import net.salma.exam.commonapi.order.OrderStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Agrégat commande : valide la commande et ses lignes, puis fait respecter le cycle de vie
 * défini par {@link OrderStatus}.
 */
@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineData> lines = new ArrayList<>();

    public OrderAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.customerId() == null || command.customerId().isBlank()) {
            throw new IllegalArgumentException("Le client de la commande est obligatoire");
        }
        if (command.lines() == null || command.lines().isEmpty()) {
            throw new IllegalArgumentException("Une commande contient au moins une ligne");
        }
        LocalDate today = LocalDate.now();
        if (command.deliveryDate() != null && command.deliveryDate().isBefore(today)) {
            throw new IllegalArgumentException("La date de livraison ne peut pas être dans le passé");
        }
        for (OrderLineData line : command.lines()) {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("Quantité invalide pour le produit " + line.productId());
            }
            if (line.discount() < 0 || line.discount() > 100) {
                throw new IllegalArgumentException("La remise doit être comprise entre 0 et 100 %");
            }
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(command.id(), command.customerId(), command.customerName(),
                today, command.deliveryDate(), command.deliveryAddress(), OrderStatus.CREEE, command.lines()));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        if (command.status() == null || !status.canMoveTo(command.status())) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + command.status());
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(orderId, status, command.status(), command.reason()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.id();
        this.customerId = event.customerId();
        this.status = event.status();
        this.lines = new ArrayList<>(event.lines());
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.newStatus();
    }
}
