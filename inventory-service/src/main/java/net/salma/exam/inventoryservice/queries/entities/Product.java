package net.salma.exam.inventoryservice.queries.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.salma.exam.commonapi.inventory.ProductDTO;
import net.salma.exam.commonapi.inventory.ProductState;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;

    @Enumerated(EnumType.STRING)
    private ProductState state;

    @ManyToOne
    private Category category;

    public ProductDTO toDTO() {
        return new ProductDTO(id, name, price, quantity, state,
                category != null ? category.getId() : null,
                category != null ? category.getName() : null);
    }
}
