package net.salma.exam.commonapi.order;

public record OrderLineDTO(String id, String productId, String productName, int quantity, double unitPrice,
                           double discount, double amount) {
}
