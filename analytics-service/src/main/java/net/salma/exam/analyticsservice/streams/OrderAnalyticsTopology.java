package net.salma.exam.analyticsservice.streams;

import net.salma.exam.analyticsservice.model.OrderPlacedMessage;
import net.salma.exam.analyticsservice.model.OrderStats;
import net.salma.exam.analyticsservice.model.WindowedOrderStats;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;

/**
 * Topologie Kafka Streams :
 * <pre>
 * orders --groupBy("ALL")--> fenêtres basculantes de 5 s --aggregate(nombre, total)--> order-stats-store
 *                                                                                  \--> topic order-stats
 * </pre>
 */
public final class OrderAnalyticsTopology {

    public static final String STORE = "order-stats-store";
    public static final String ALL_ORDERS = "ALL";
    public static final Duration WINDOW = Duration.ofSeconds(5);

    private OrderAnalyticsTopology() {
    }

    public static KStream<String, WindowedOrderStats> build(StreamsBuilder builder, String inputTopic,
                                                           String outputTopic) {
        JsonSerde<OrderPlacedMessage> orderSerde = new JsonSerde<>(OrderPlacedMessage.class).noTypeInfo().ignoreTypeHeaders();
        JsonSerde<OrderStats> statsSerde = new JsonSerde<>(OrderStats.class).noTypeInfo().ignoreTypeHeaders();
        JsonSerde<WindowedOrderStats> resultSerde = new JsonSerde<>(WindowedOrderStats.class).noTypeInfo().ignoreTypeHeaders();

        KStream<String, WindowedOrderStats> results = builder
                .stream(inputTopic, Consumed.with(Serdes.String(), orderSerde))
                .filter((key, order) -> order != null)
                .groupBy((key, order) -> ALL_ORDERS, Grouped.with(Serdes.String(), orderSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(WINDOW))
                .aggregate(OrderStats::new,
                        (key, order, stats) -> stats.add(order.total()),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(statsSerde))
                .toStream()
                .map((window, stats) -> KeyValue.pair(window.key(), WindowedOrderStats.of(
                        window.window().startTime(), window.window().endTime(), stats)));

        results.to(outputTopic, Produced.with(Serdes.String(), resultSerde));
        return results;
    }
}
