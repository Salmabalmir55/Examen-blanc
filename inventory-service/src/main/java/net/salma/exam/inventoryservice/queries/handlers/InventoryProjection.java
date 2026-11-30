package net.salma.exam.inventoryservice.queries.handlers;

import lombok.extern.slf4j.Slf4j;
import net.salma.exam.commonapi.inventory.CategoryCreatedEvent;
import net.salma.exam.commonapi.inventory.CategoryUpdatedEvent;
import net.salma.exam.commonapi.inventory.ProductCreatedEvent;
import net.salma.exam.commonapi.inventory.ProductStateChangedEvent;
import net.salma.exam.commonapi.inventory.ProductStockDecreasedEvent;
import net.salma.exam.commonapi.inventory.ProductStockIncreasedEvent;
import net.salma.exam.commonapi.inventory.ProductUpdatedEvent;
import net.salma.exam.inventoryservice.queries.entities.Category;
import net.salma.exam.inventoryservice.queries.entities.Product;
import net.salma.exam.inventoryservice.queries.repositories.CategoryRepository;
import net.salma.exam.inventoryservice.queries.repositories.ProductRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Projection des catégories et produits dans le modèle de lecture.
 * Un seul groupe de traitement garantit l'ordre « catégorie créée » puis « produit créé ».
 */
@Component
@ProcessingGroup("inventory-projection")
@Transactional
@Slf4j
public class InventoryProjection {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryProjection(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(new Category(event.id(), event.name(), event.description()));
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {
        categoryRepository.findById(event.id()).ifPresent(category -> {
            category.setName(event.name());
            category.setDescription(event.description());
        });
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Projection : produit créé {} ({})", event.name(), event.id());
        Product product = new Product();
        product.setId(event.id());
        product.setName(event.name());
        product.setPrice(event.price());
        product.setQuantity(event.quantity());
        product.setState(event.state());
        product.setCategory(categoryRepository.findById(event.categoryId()).orElse(null));
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        productRepository.findById(event.id()).ifPresent(product -> {
            product.setName(event.name());
            product.setPrice(event.price());
            product.setCategory(categoryRepository.findById(event.categoryId()).orElse(null));
        });
    }

    @EventHandler
    public void on(ProductStockIncreasedEvent event) {
        productRepository.findById(event.id()).ifPresent(product -> product.setQuantity(event.newQuantity()));
    }

    @EventHandler
    public void on(ProductStockDecreasedEvent event) {
        log.info("Projection : stock de {} diminué de {} (commande {})", event.id(), event.quantity(),
                event.orderId());
        productRepository.findById(event.id()).ifPresent(product -> product.setQuantity(event.newQuantity()));
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        productRepository.findById(event.id()).ifPresent(product -> product.setState(event.newState()));
    }

    @ResetHandler
    public void reset() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }
}
