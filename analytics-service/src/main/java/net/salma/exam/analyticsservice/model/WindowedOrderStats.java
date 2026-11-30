package net.salma.exam.analyticsservice.model;

import java.time.Instant;

/**
 * Résultat d'une fenêtre temporelle de 5 secondes.
 */
public record WindowedOrderStats(Instant windowStart, Instant windowEnd, long count, double total,
                                 double average) {

    public static WindowedOrderStats of(Instant start, Instant end, OrderStats stats) {
        double average = stats.getCount() == 0 ? 0 : stats.getTotal() / stats.getCount();
        return new WindowedOrderStats(start, end, stats.getCount(), round(stats.getTotal()), round(average));
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
