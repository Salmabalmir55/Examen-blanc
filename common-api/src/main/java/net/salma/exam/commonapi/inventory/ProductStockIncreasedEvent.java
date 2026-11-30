package net.salma.exam.commonapi.inventory;

public record ProductStockIncreasedEvent(String id, int quantity, int newQuantity, String orderId) {
}
