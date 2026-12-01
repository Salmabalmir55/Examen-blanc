package net.salma.exam.orderqueryservice.kafka;

import lombok.extern.slf4j.Slf4j;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Pont entre Axon et Kafka : chaque commande créée est publiée sur le topic {@code orders}
 * pour l'analyse en temps réel (Kafka Streams). Groupe de traitement séparé de la projection.
 */
@Component
@ProcessingGroup("kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, OrderPlacedMessage> kafkaTemplate;
    private final String topic;

    public OrderKafkaPublisher(KafkaTemplate<String, OrderPlacedMessage> kafkaTemplate,
                               @Value("${app.kafka.orders-topic:orders}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(OrderCreatedEvent event, @Timestamp Instant timestamp) {
        OrderPlacedMessage message = new OrderPlacedMessage(event.id(), event.customerId(), event.customerName(),
                event.total(), event.lines().size(), timestamp);
        kafkaTemplate.send(topic, event.id(), message).join();
        log.info("Kafka : commande {} publiée sur {} (total {})", event.id(), topic, event.total());
    }
}
