package net.salma.exam.commonapi.inventory;

public record ProductDTO(String id, String name, double price, int quantity, ProductState state,
                         String categoryId, String categoryName) {
}
