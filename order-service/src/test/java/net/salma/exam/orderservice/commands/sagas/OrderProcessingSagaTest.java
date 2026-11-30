package net.salma.exam.orderservice.commands.sagas;

import net.salma.exam.commonapi.inventory.DecreaseProductStockCommand;
import net.salma.exam.commonapi.inventory.IncreaseProductStockCommand;
import net.salma.exam.commonapi.order.ChangeOrderStatusCommand;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import net.salma.exam.commonapi.order.OrderLineData;
import net.salma.exam.commonapi.order.OrderStatus;
import net.salma.exam.commonapi.order.OrderStatusChangedEvent;
import org.axonframework.test.saga.SagaTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class OrderProcessingSagaTest {

    private static final OrderCreatedEvent CREATED = new OrderCreatedEvent("O1", "C1", "Salma", LocalDate.now(),
            LocalDate.now().plusDays(2), "Casablanca", OrderStatus.CREEE, List.of(
            new OrderLineData("L1", "P1", "Clavier", 2, 100, 0),
            new OrderLineData("L2", "P2", "Souris", 1, 50, 0)));

    private SagaTestFixture<OrderProcessingSaga> fixture;

    @BeforeEach
    void setUp() {
        fixture = new SagaTestFixture<>(OrderProcessingSaga.class);
    }

    @Test
    void commandeCreeeReserveLeStockPuisActiveLaCommande() {
        fixture.givenNoPriorActivity()
                .whenPublishingA(CREATED)
                .expectActiveSagas(1)
                .expectDispatchedCommands(
                        new DecreaseProductStockCommand("P1", 2, "O1"),
                        new DecreaseProductStockCommand("P2", 1, "O1"),
                        new ChangeOrderStatusCommand("O1", OrderStatus.ACTIVEE, "Stock réservé pour toutes les lignes"));
    }

    @Test
    void commandeActiveePuisAbandonneeRestitueLeStock() {
        fixture.givenAPublished(CREATED)
                .whenPublishingA(new OrderStatusChangedEvent("O1", OrderStatus.ACTIVEE, OrderStatus.ABANDONNEE, "client"))
                .expectActiveSagas(0)
                .expectDispatchedCommands(
                        new IncreaseProductStockCommand("P1", 2, "O1"),
                        new IncreaseProductStockCommand("P2", 1, "O1"));
    }

    @Test
    void commandeLivreeTermineLaSaga() {
        fixture.givenAPublished(CREATED)
                .whenPublishingA(new OrderStatusChangedEvent("O1", OrderStatus.EXPEDIEE, OrderStatus.LIVREE, null))
                .expectActiveSagas(0)
                .expectNoDispatchedCommands();
    }
}
