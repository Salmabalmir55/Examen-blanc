package net.salma.exam.inventoryqueryservice.repositories;

import net.salma.exam.inventoryqueryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {

    List<Product> findByCategoryId(String categoryId);
}
