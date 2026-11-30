package net.salma.exam.commonapi.order;

import java.time.LocalDate;
import java.util.List;

public record OrderCreatedEvent(String id, String customerId, String customerName, LocalDate orderDate,
                                LocalDate deliveryDate, String deliveryAddress, OrderStatus status,
                                List<OrderLineData> lines) {

    public double total() {
        return lines.stream().mapToDouble(OrderLineData::amount).sum();
    }
}
