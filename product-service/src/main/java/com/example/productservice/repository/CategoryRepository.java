package com.example.productservice.repository;

import com.example.productservice.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data writes the implementation for you at startup: you get save(), findById(),
 * findAll(), delete()... for free. Extra queries are derived from the method name:
 * {@code findByName} becomes {@code SELECT ... FROM categories WHERE name = ?}.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);
}
