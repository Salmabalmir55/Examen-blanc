package net.salma.exam.inventoryqueryservice.controllers;

import net.salma.exam.commonapi.inventory.CategoryDTO;
import net.salma.exam.commonapi.inventory.Categories;
import net.salma.exam.commonapi.inventory.Products;
import net.salma.exam.commonapi.inventory.GetAllCategoriesQuery;
import net.salma.exam.commonapi.inventory.GetAllProductsQuery;
import net.salma.exam.commonapi.inventory.GetCategoryByIdQuery;
import net.salma.exam.commonapi.inventory.GetProductByIdQuery;
import net.salma.exam.commonapi.inventory.GetProductsByCategoryQuery;
import net.salma.exam.commonapi.inventory.ProductDTO;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<List<CategoryDTO>> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.instanceOf(Categories.class))
                .thenApply(Categories::items);
    }

    @GetMapping("/categories/{id}")
    public CompletableFuture<CategoryDTO> category(@PathVariable String id) {
        return queryGateway.query(new GetCategoryByIdQuery(id), ResponseTypes.instanceOf(CategoryDTO.class));
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<ProductDTO>> productsOfCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.instanceOf(Products.class))
                .thenApply(Products::items);
    }

    @GetMapping("/products")
    public CompletableFuture<List<ProductDTO>> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.instanceOf(Products.class))
                .thenApply(Products::items);
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<ProductDTO> product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(ProductDTO.class));
    }
}
