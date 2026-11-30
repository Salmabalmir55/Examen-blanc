package net.salma.exam.commonapi.order;

import java.time.LocalDate;
import java.util.List;

public record OrderDTO(String id, String customerId, String customerName, LocalDate orderDate,
                       LocalDate deliveryDate, String deliveryAddress, OrderStatus status, String statusReason,
                       double total, List<OrderLineDTO> lines) {
}
