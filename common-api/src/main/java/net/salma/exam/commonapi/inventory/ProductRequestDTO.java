package net.salma.exam.commonapi.inventory;

public record ProductRequestDTO(String name, double price, int quantity, String categoryId) {
}
