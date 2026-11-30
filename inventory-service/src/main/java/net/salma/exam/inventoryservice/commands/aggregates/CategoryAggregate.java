package net.salma.exam.inventoryservice.commands.aggregates;

import net.salma.exam.commonapi.inventory.CategoryCreatedEvent;
import net.salma.exam.commonapi.inventory.CategoryUpdatedEvent;
import net.salma.exam.commonapi.inventory.CreateCategoryCommand;
import net.salma.exam.commonapi.inventory.UpdateCategoryCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    public CategoryAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        requireName(command.name());
        AggregateLifecycle.apply(new CategoryCreatedEvent(command.id(), command.name(), command.description()));
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand command) {
        requireName(command.name());
        AggregateLifecycle.apply(new CategoryUpdatedEvent(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.categoryId = event.id();
        this.name = event.name();
        this.description = event.description();
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        this.name = event.name();
        this.description = event.description();
    }

    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        }
    }
}
