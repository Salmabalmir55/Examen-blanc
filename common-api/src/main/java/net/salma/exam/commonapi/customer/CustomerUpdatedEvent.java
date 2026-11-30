package net.salma.exam.commonapi.customer;

public record CustomerUpdatedEvent(String id, String name, String address, String email, String phone) {
}
