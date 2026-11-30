package net.salma.exam.commonapi.inventory;

public record ProductStateChangedEvent(String id, ProductState oldState, ProductState newState) {
}
