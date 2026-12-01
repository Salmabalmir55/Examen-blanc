package net.salma.exam.inventoryqueryservice.repositories;

import net.salma.exam.inventoryqueryservice.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
