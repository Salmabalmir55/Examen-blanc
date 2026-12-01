package net.salma.exam.orderqueryservice.kafka;

import java.time.Instant;

/**
 * Message publié sur le topic Kafka des commandes, consommé par Analytics-Service.
 */
public record OrderPlacedMessage(String orderId, String customerId, String customerName, double total,
                                 int lineCount, Instant timestamp) {
}
