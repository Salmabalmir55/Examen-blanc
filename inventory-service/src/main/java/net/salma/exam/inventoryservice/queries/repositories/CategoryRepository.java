package net.salma.exam.inventoryservice.queries.repositories;

import net.salma.exam.inventoryservice.queries.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
