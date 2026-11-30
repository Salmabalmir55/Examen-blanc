package net.salma.exam.orderservice.queries.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.salma.exam.commonapi.order.OrderLineDTO;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class OrderLine {

    @Id
    private String id;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double discount;
    private double amount;

    @ManyToOne
    private Order order;

    public OrderLineDTO toDTO() {
        return new OrderLineDTO(id, productId, productName, quantity, unitPrice, discount, amount);
    }
}
