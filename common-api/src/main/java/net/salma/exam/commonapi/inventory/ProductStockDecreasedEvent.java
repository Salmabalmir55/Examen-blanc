package net.salma.exam.commonapi.inventory;

public record ProductStockDecreasedEvent(String id, int quantity, int newQuantity, String orderId) {
}
