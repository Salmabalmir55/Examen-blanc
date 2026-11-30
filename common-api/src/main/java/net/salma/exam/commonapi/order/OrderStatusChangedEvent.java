package net.salma.exam.commonapi.order;

public record OrderStatusChangedEvent(String id, OrderStatus oldStatus, OrderStatus newStatus, String reason) {
}
