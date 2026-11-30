package net.salma.exam.commonapi.customer;

public record CustomerCreatedEvent(String id, String name, String address, String email, String phone) {
}
