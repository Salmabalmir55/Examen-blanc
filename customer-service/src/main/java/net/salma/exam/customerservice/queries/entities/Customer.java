package net.salma.exam.customerservice.queries.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.salma.exam.commonapi.customer.CustomerDTO;

/**
 * Modèle de lecture du client (table MySQL alimentée par la projection).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerDTO toDTO() {
        return new CustomerDTO(id, name, address, email, phone);
    }
}
