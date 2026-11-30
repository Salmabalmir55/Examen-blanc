package net.salma.exam.analyticsservice.streams;

import net.salma.exam.analyticsservice.model.WindowedOrderStats;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.KStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableKafkaStreams
public class KafkaStreamsConfig {

    @Value("${app.kafka.orders-topic:orders}")
    private String ordersTopic;

    @Value("${app.kafka.stats-topic:order-stats}")
    private String statsTopic;

    /** Les topics sont créés avant le démarrage de Kafka Streams (topic source obligatoire). */
    @Bean
    NewTopic ordersTopic() {
        return TopicBuilder.name(ordersTopic).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic statsTopic() {
        return TopicBuilder.name(statsTopic).partitions(1).replicas(1).build();
    }

    @Bean
    KStream<String, WindowedOrderStats> orderAnalyticsStream(StreamsBuilder builder) {
        return OrderAnalyticsTopology.build(builder, ordersTopic, statsTopic);
    }
}
