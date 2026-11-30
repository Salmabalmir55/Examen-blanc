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
import net.salma.exam.commonapi.inventory.ProductUpdatedEvent;
import net.salma.exam.commonapi.inventory.UpdateProductCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Agrégat produit : garantit les règles du stock.
 * <ul>
 *     <li>le stock ne devient jamais négatif ;</li>
 *     <li>un produit abandonné ou en production ne peut pas être commandé ;</li>
 *     <li>stock à zéro : RUPTURE ; réapprovisionnement d'un produit en rupture : DISPONIBLE.</li>
 * </ul>
 */
@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    public ProductAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        validate(command.name(), command.price());
        if (command.quantity() < 0) {
            throw new IllegalArgumentException("La quantité initiale ne peut pas être négative");
        }
        ProductState initialState = command.quantity() > 0 ? ProductState.DISPONIBLE : ProductState.RUPTURE;
        AggregateLifecycle.apply(new ProductCreatedEvent(command.id(), command.name(), command.price(),
                command.quantity(), initialState, command.categoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand command) {
        validate(command.name(), command.price());
        AggregateLifecycle.apply(new ProductUpdatedEvent(command.id(), command.name(), command.price(),
                command.categoryId()));
    }

    @CommandHandler
    public void handle(IncreaseProductStockCommand command) {
        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("La quantité ajoutée doit être strictement positive");
        }
        AggregateLifecycle.apply(new ProductStockIncreasedEvent(productId, command.quantity(),
                quantity + command.quantity(), command.orderId()));
        if (state == ProductState.RUPTURE) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(productId, state, ProductState.DISPONIBLE));
        }
    }

    @CommandHandler
    public void handle(DecreaseProductStockCommand command) {
        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("La quantité commandée doit être strictement positive");
        }
        if (state == ProductState.ABANDON || state == ProductState.PRODUCTION) {
            throw new IllegalStateException("Le produit " + name + " n'est pas commandable (état " + state + ")");
        }
        if (command.quantity() > quantity) {
            throw new IllegalStateException("Stock insuffisant pour " + name + " : " + quantity
                    + " disponible(s), " + command.quantity() + " demandé(s)");
        }
        int remaining = quantity - command.quantity();
        AggregateLifecycle.apply(new ProductStockDecreasedEvent(productId, command.quantity(), remaining,
                command.orderId()));
        if (remaining == 0) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(productId, state, ProductState.RUPTURE));
        }
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        if (command.state() == null || command.state() == state) {
            throw new IllegalArgumentException("Nouvel état invalide : " + command.state());
        }
        if (command.state() == ProductState.DISPONIBLE && quantity == 0) {
            throw new IllegalStateException("Un produit sans stock ne peut pas être disponible");
        }
        AggregateLifecycle.apply(new ProductStateChangedEvent(productId, state, command.state()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.id();
        this.name = event.name();
        this.price = event.price();
        this.quantity = event.quantity();
        this.state = event.state();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        this.name = event.name();
        this.price = event.price();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductStockIncreasedEvent event) {
        this.quantity = event.newQuantity();
    }

    @EventSourcingHandler
    public void on(ProductStockDecreasedEvent event) {
        this.quantity = event.newQuantity();
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.newState();
    }

    private static void validate(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
    }
}
