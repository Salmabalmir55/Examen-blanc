package net.salma.exam.orderservice.commands.aggregates;

import net.salma.exam.commonapi.order.ChangeOrderStatusCommand;
import net.salma.exam.commonapi.order.CreateOrderCommand;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import net.salma.exam.commonapi.order.OrderLineData;
import net.salma.exam.commonapi.order.OrderStatus;
import net.salma.exam.commonapi.order.OrderStatusChangedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderAggregateTest {

    private static final LocalDate DELIVERY = LocalDate.now().plusDays(3);
    private static final List<OrderLineData> LINES = List.of(
            new OrderLineData("L1", "P1", "Clavier", 2, 100, 10),
            new OrderLineData("L2", "P2", "Souris", 1, 50, 0));

    private FixtureConfiguration<OrderAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(OrderAggregate.class);
    }

    private static OrderCreatedEvent created() {
        return new OrderCreatedEvent("O1", "C1", "Salma", LocalDate.now(), DELIVERY, "Casablanca",
                OrderStatus.CREEE, LINES);
    }

    @Test
    void creerUneCommandeEmetOrderCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", "Salma", DELIVERY, "Casablanca", LINES))
                .expectEvents(created());
    }

    @Test
    void leTotalTientCompteDeLaRemise() {
        assertThat(created().total()).isEqualTo(2 * 100 * 0.9 + 50);
    }

    @Test
    void commandeSansLigneEstRefusee() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", "Salma", DELIVERY, "Casablanca", List.of()))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void remiseHorsBornesEstRefusee() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", "Salma", DELIVERY, "Casablanca",
                        List.of(new OrderLineData("L1", "P1", "Clavier", 1, 100, 120))))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void activerUneCommandeCreee() {
        fixture.given(created())
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.ACTIVEE, "ok"))
                .expectEvents(new OrderStatusChangedEvent("O1", OrderStatus.CREEE, OrderStatus.ACTIVEE, "ok"));
    }

    @Test
    void uneCommandeCreeeNePeutPasEtreLivree() {
        fixture.given(created())
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.LIVREE, null))
                .expectException(IllegalStateException.class);
    }

    @Test
    void uneCommandeExpedieeNePeutPlusEtreAbandonnee() {
        fixture.given(created(),
                        new OrderStatusChangedEvent("O1", OrderStatus.CREEE, OrderStatus.ACTIVEE, null),
                        new OrderStatusChangedEvent("O1", OrderStatus.ACTIVEE, OrderStatus.EN_PREPARATION, null),
                        new OrderStatusChangedEvent("O1", OrderStatus.EN_PREPARATION, OrderStatus.EXPEDIEE, null))
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.ABANDONNEE, "trop tard"))
                .expectException(IllegalStateException.class);
    }
}
