package net.salma.exam.analyticsservice.streams;

import net.salma.exam.analyticsservice.model.OrderPlacedMessage;
import net.salma.exam.analyticsservice.model.WindowedOrderStats;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class OrderAnalyticsTopologyTest {

    private static final Instant T0 = Instant.parse("2026-11-30T10:00:00Z");

    private TopologyTestDriver driver;
    private TestInputTopic<String, OrderPlacedMessage> orders;
    private TestOutputTopic<String, WindowedOrderStats> stats;

    @BeforeEach
    void setUp() {
        StreamsBuilder builder = new StreamsBuilder();
        OrderAnalyticsTopology.build(builder, "orders", "order-stats");
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "analytics-test");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");
        driver = new TopologyTestDriver(builder.build(), props);
        orders = driver.createInputTopic("orders", Serdes.String().serializer(),
                new JsonSerde<>(OrderPlacedMessage.class).noTypeInfo().serializer());
        stats = driver.createOutputTopic("order-stats", Serdes.String().deserializer(),
                new JsonSerde<>(WindowedOrderStats.class).ignoreTypeHeaders().deserializer());
    }

    @AfterEach
    void tearDown() {
        driver.close();
    }

    private void order(String id, double total, int secondsAfterT0) {
        Instant time = T0.plusSeconds(secondsAfterT0);
        orders.pipeInput(id, new OrderPlacedMessage(id, "C1", "Salma", total, 1, time), time);
    }

    @Test
    void compteEtTotaliseLesCommandesParFenetreDeCinqSecondes() {
        order("O1", 100, 0);
        order("O2", 50, 2);
        order("O3", 25.5, 4);   // même fenêtre [10:00:00, 10:00:05[
        order("O4", 200, 6);    // fenêtre suivante [10:00:05, 10:00:10[

        Map<Instant, WindowedOrderStats> lastByWindow = new LinkedHashMap<>();
        stats.readValuesToList().forEach(value -> lastByWindow.put(value.windowStart(), value));

        assertThat(lastByWindow).hasSize(2);
        WindowedOrderStats first = lastByWindow.get(T0);
        assertThat(first.count()).isEqualTo(3);
        assertThat(first.total()).isEqualTo(175.5);
        assertThat(first.average()).isEqualTo(58.5);
        assertThat(first.windowEnd()).isEqualTo(T0.plusSeconds(5));

        WindowedOrderStats second = lastByWindow.get(T0.plusSeconds(5));
        assertThat(second.count()).isEqualTo(1);
        assertThat(second.total()).isEqualTo(200);
    }

    @Test
    void leStoreFenetreEstInterrogeable() {
        order("O1", 10, 1);
        order("O2", 30, 3);

        var store = driver.<String, net.salma.exam.analyticsservice.model.OrderStats>getWindowStore(
                OrderAnalyticsTopology.STORE);
        var value = store.fetch(OrderAnalyticsTopology.ALL_ORDERS, T0.toEpochMilli());

        assertThat(value.getCount()).isEqualTo(2);
        assertThat(value.getTotal()).isEqualTo(40);
    }
}
