package net.salma.exam.orderservice.commands.sagas;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.extern.slf4j.Slf4j;
import net.salma.exam.commonapi.inventory.DecreaseProductStockCommand;
import net.salma.exam.commonapi.inventory.IncreaseProductStockCommand;
import net.salma.exam.commonapi.order.ChangeOrderStatusCommand;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import net.salma.exam.commonapi.order.OrderLineData;
import net.salma.exam.commonapi.order.OrderStatus;
import net.salma.exam.commonapi.order.OrderStatusChangedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * Saga de traitement d'une commande (transaction distribuée entre Order-Service et Inventory-Service).
 * <ol>
 *     <li>Commande créée : réserve le stock de chaque ligne (commandes routées par Axon Server vers l'inventaire).</li>
 *     <li>Toutes les réservations réussies : la commande passe à ACTIVEE.</li>
 *     <li>Une réservation échoue : compensation (restitution du stock déjà réservé) et commande ABANDONNEE.</li>
 *     <li>Commande activée puis abandonnée : le stock réservé est restitué.</li>
 *     <li>Commande livrée : fin de la saga.</li>
 * </ol>
 */
@Saga
@Slf4j
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class OrderProcessingSaga {

    private String orderId;
    private List<ReservedStock> reservedStocks = new ArrayList<>();

    @Autowired
    private transient CommandGateway commandGateway;

    @StartSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(OrderCreatedEvent event) {
        this.orderId = event.id();
        try {
            for (OrderLineData line : event.lines()) {
                commandGateway.sendAndWait(new DecreaseProductStockCommand(line.productId(), line.quantity(), orderId));
                reservedStocks.add(new ReservedStock(line.productId(), line.quantity()));
            }
            commandGateway.sendAndWait(new ChangeOrderStatusCommand(orderId, OrderStatus.ACTIVEE,
                    "Stock réservé pour toutes les lignes"));
        } catch (Exception exception) {
            log.warn("Commande {} : réservation impossible ({})", orderId, exception.getMessage());
            releaseReservedStocks();
            commandGateway.sendAndWait(new ChangeOrderStatusCommand(orderId, OrderStatus.ABANDONNEE,
                    "Réservation du stock impossible : " + exception.getMessage()));
            SagaLifecycle.end();
        }
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(OrderStatusChangedEvent event) {
        if (event.newStatus() == OrderStatus.ABANDONNEE) {
            releaseReservedStocks();
            SagaLifecycle.end();
        } else if (event.newStatus() == OrderStatus.LIVREE) {
            SagaLifecycle.end();
        }
    }

    private void releaseReservedStocks() {
        reservedStocks.forEach(reserved -> commandGateway.sendAndWait(
                new IncreaseProductStockCommand(reserved.productId(), reserved.quantity(), orderId)));
        reservedStocks.clear();
    }

    /** Quantité réservée pour un produit (état de la saga, sérialisé en JSON). */
    public record ReservedStock(String productId, int quantity) {
    }
}
