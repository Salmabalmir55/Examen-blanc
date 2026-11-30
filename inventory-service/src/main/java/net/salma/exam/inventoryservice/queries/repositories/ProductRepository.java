package net.salma.exam.inventoryservice.queries.repositories;

import net.salma.exam.inventoryservice.queries.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {

    List<Product> findByCategoryId(String categoryId);
}
