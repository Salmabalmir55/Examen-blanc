package net.salma.exam.orderservice.queries.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.salma.exam.commonapi.order.OrderDTO;
import net.salma.exam.commonapi.order.OrderStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    private String id;
    private String customerId;
    private String customerName;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private String statusReason;
    private double total;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLine> lines = new ArrayList<>();

    public OrderDTO toDTO() {
        return new OrderDTO(id, customerId, customerName, orderDate, deliveryDate, deliveryAddress, status,
                statusReason, total, lines.stream().map(OrderLine::toDTO).toList());
    }
}
