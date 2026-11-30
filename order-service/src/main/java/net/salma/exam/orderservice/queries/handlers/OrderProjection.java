package net.salma.exam.orderservice.queries.handlers;

import lombok.extern.slf4j.Slf4j;
import net.salma.exam.commonapi.order.OrderCreatedEvent;
import net.salma.exam.commonapi.order.OrderStatusChangedEvent;
import net.salma.exam.orderservice.queries.entities.Order;
import net.salma.exam.orderservice.queries.entities.OrderLine;
import net.salma.exam.orderservice.queries.repositories.OrderRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("order-projection")
@Transactional
@Slf4j
public class OrderProjection {

    private final OrderRepository orderRepository;

    public OrderProjection(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Projection : commande créée {} ({} ligne(s))", event.id(), event.lines().size());
        Order order = new Order();
        order.setId(event.id());
        order.setCustomerId(event.customerId());
        order.setCustomerName(event.customerName());
        order.setOrderDate(event.orderDate());
        order.setDeliveryDate(event.deliveryDate());
        order.setDeliveryAddress(event.deliveryAddress());
        order.setStatus(event.status());
        order.setTotal(event.total());
        event.lines().forEach(data -> {
            OrderLine line = new OrderLine();
            line.setId(data.id());
            line.setProductId(data.productId());
            line.setProductName(data.productName());
            line.setQuantity(data.quantity());
            line.setUnitPrice(data.unitPrice());
            line.setDiscount(data.discount());
            line.setAmount(data.amount());
            line.setOrder(order);
            order.getLines().add(line);
        });
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        orderRepository.findById(event.id()).ifPresent(order -> {
            order.setStatus(event.newStatus());
            order.setStatusReason(event.reason());
        });
    }

    @ResetHandler
    public void reset() {
        orderRepository.deleteAll();
    }
}
