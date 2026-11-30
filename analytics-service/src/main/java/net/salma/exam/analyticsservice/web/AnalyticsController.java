package net.salma.exam.analyticsservice.web;

import net.salma.exam.analyticsservice.model.OrderStats;
import net.salma.exam.analyticsservice.model.WindowedOrderStats;
import net.salma.exam.analyticsservice.streams.OrderAnalyticsTopology;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Interrogation interactive du store Kafka Streams (« interactive queries »).
 */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final StreamsBuilderFactoryBean streamsFactory;

    public AnalyticsController(StreamsBuilderFactoryBean streamsFactory) {
        this.streamsFactory = streamsFactory;
    }

    /** Fenêtres de 5 secondes des {@code seconds} dernières secondes (60 par défaut), de la plus récente à la plus ancienne. */
    @GetMapping("/stats")
    public List<WindowedOrderStats> stats(@RequestParam(defaultValue = "60") long seconds) {
        Instant to = Instant.now();
        Instant from = to.minusSeconds(seconds);
        List<WindowedOrderStats> windows = new ArrayList<>();
        try (WindowStoreIterator<OrderStats> iterator =
                     store().backwardFetch(OrderAnalyticsTopology.ALL_ORDERS, from, to)) {
            while (iterator.hasNext()) {
                KeyValue<Long, OrderStats> entry = iterator.next();
                Instant start = Instant.ofEpochMilli(entry.key);
                windows.add(WindowedOrderStats.of(start, start.plus(OrderAnalyticsTopology.WINDOW), entry.value));
            }
        }
        return windows;
    }

    /** Fenêtre en cours (ou la plus récente des 5 dernières secondes). */
    @GetMapping("/stats/current")
    public WindowedOrderStats current() {
        List<WindowedOrderStats> windows = stats(OrderAnalyticsTopology.WINDOW.toSeconds());
        if (windows.isEmpty()) {
            Instant now = Instant.now();
            return WindowedOrderStats.of(now, now.plus(OrderAnalyticsTopology.WINDOW), new OrderStats());
        }
        return windows.get(0);
    }

    private ReadOnlyWindowStore<String, OrderStats> store() {
        KafkaStreams streams = streamsFactory.getKafkaStreams();
        if (streams == null || streams.state() != KafkaStreams.State.RUNNING) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kafka Streams n'est pas encore prêt");
        }
        return streams.store(StoreQueryParameters.fromNameAndType(OrderAnalyticsTopology.STORE,
                QueryableStoreTypes.windowStore()));
    }
}
