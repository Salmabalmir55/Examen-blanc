package net.salma.exam.analyticsservice.model;

import java.time.Instant;

/**
 * Message JSON publié par Order-Service sur le topic {@code orders}.
 */
public record OrderPlacedMessage(String orderId, String customerId, String customerName, double total,
                                 int lineCount, Instant timestamp) {
}
