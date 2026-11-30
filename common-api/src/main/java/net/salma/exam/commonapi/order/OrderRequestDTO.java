package net.salma.exam.commonapi.order;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO(String customerId, LocalDate deliveryDate, String deliveryAddress,
                              List<OrderLineRequestDTO> lines) {
}
