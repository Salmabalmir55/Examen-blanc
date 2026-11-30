package net.salma.exam.inventoryservice.commands.aggregates;

import net.salma.exam.commonapi.inventory.ChangeProductStateCommand;
import net.salma.exam.commonapi.inventory.CreateProductCommand;
import net.salma.exam.commonapi.inventory.DecreaseProductStockCommand;
import net.salma.exam.commonapi.inventory.IncreaseProductStockCommand;
import net.salma.exam.commonapi.inventory.ProductCreatedEvent;
import net.salma.exam.commonapi.inventory.ProductState;
import net.salma.exam.commonapi.inventory.ProductStateChangedEvent;
import net.salma.exam.commonapi.inventory.ProductStockDecreasedEvent;
import net.salma.exam.commonapi.inventory.ProductStockIncreasedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductAggregateTest {

    private static final ProductCreatedEvent CREATED =
            new ProductCreatedEvent("P1", "Clavier", 250, 5, ProductState.DISPONIBLE, "CAT1");

    private FixtureConfiguration<ProductAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ProductAggregate.class);
    }

    @Test
    void produitSansStockEstCreeEnRupture() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand("P1", "Clavier", 250, 0, "CAT1"))
                .expectEvents(new ProductCreatedEvent("P1", "Clavier", 250, 0, ProductState.RUPTURE, "CAT1"));
    }

    @Test
    void sortieDeStockDiminueLaQuantite() {
        fixture.given(CREATED)
                .when(new DecreaseProductStockCommand("P1", 2, "O1"))
                .expectEvents(new ProductStockDecreasedEvent("P1", 2, 3, "O1"));
    }

    @Test
    void viderLeStockPasseLeProduitEnRupture() {
        fixture.given(CREATED)
                .when(new DecreaseProductStockCommand("P1", 5, "O1"))
                .expectEvents(new ProductStockDecreasedEvent("P1", 5, 0, "O1"),
                        new ProductStateChangedEvent("P1", ProductState.DISPONIBLE, ProductState.RUPTURE));
    }

    @Test
    void stockInsuffisantEstRefuse() {
        fixture.given(CREATED)
                .when(new DecreaseProductStockCommand("P1", 6, "O1"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void produitAbandonneNePeutPasEtreCommande() {
        fixture.given(CREATED, new ProductStateChangedEvent("P1", ProductState.DISPONIBLE, ProductState.ABANDON))
                .when(new DecreaseProductStockCommand("P1", 1, "O1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void reapprovisionnerUnProduitEnRuptureLeRendDisponible() {
        fixture.given(new ProductCreatedEvent("P1", "Clavier", 250, 0, ProductState.RUPTURE, "CAT1"))
                .when(new IncreaseProductStockCommand("P1", 10, null))
                .expectEvents(new ProductStockIncreasedEvent("P1", 10, 10, null),
                        new ProductStateChangedEvent("P1", ProductState.RUPTURE, ProductState.DISPONIBLE));
    }

    @Test
    void produitSansStockNePeutPasEtreDeclareDisponible() {
        fixture.given(new ProductCreatedEvent("P1", "Clavier", 250, 0, ProductState.RUPTURE, "CAT1"))
                .when(new ChangeProductStateCommand("P1", ProductState.DISPONIBLE))
                .expectException(IllegalStateException.class);
    }
}
