package net.salma.exam.inventoryqueryservice.handlers;

import net.salma.exam.commonapi.ResourceNotFoundException;
import net.salma.exam.commonapi.inventory.CategoryDTO;
import net.salma.exam.commonapi.inventory.Categories;
import net.salma.exam.commonapi.inventory.Products;
import net.salma.exam.commonapi.inventory.GetAllCategoriesQuery;
import net.salma.exam.commonapi.inventory.GetAllProductsQuery;
import net.salma.exam.commonapi.inventory.GetCategoryByIdQuery;
import net.salma.exam.commonapi.inventory.GetProductByIdQuery;
import net.salma.exam.commonapi.inventory.GetProductsByCategoryQuery;
import net.salma.exam.commonapi.inventory.ProductDTO;
import net.salma.exam.inventoryqueryservice.entities.Category;
import net.salma.exam.inventoryqueryservice.entities.Product;
import net.salma.exam.inventoryqueryservice.repositories.CategoryRepository;
import net.salma.exam.inventoryqueryservice.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
public class InventoryQueryHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryQueryHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public Categories on(GetAllCategoriesQuery query) {
        return new Categories(categoryRepository.findAll().stream().map(Category::toDTO).toList());
    }

    @QueryHandler
    public CategoryDTO on(GetCategoryByIdQuery query) {
        return categoryRepository.findById(query.id()).map(Category::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + query.id()));
    }

    @QueryHandler
    public Products on(GetAllProductsQuery query) {
        return new Products(productRepository.findAll().stream().map(Product::toDTO).toList());
    }

    /** Également appelée par Order-Service (via Axon Server) pour lire le nom et le prix d'un produit. */
    @QueryHandler
    public ProductDTO on(GetProductByIdQuery query) {
        return productRepository.findById(query.id()).map(Product::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + query.id()));
    }

    @QueryHandler
    public Products on(GetProductsByCategoryQuery query) {
        return new Products(productRepository.findByCategoryId(query.categoryId()).stream()
                .map(Product::toDTO).toList());
    }
}
