package net.salma.exam.commonapi.inventory;

public record ProductUpdatedEvent(String id, String name, double price, String categoryId) {
}
