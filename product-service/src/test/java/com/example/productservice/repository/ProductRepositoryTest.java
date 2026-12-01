package com.example.productservice.repository;

import com.example.productservice.TestcontainersConfiguration;
import com.example.productservice.entity.Category;
import com.example.productservice.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A JPA slice test: only repositories, Hibernate, Flyway and a DataSource are started.
 * It runs against a real PostgreSQL (Testcontainers), so the Flyway SQL, the entity
 * mappings ({@code ddl-auto: validate}) and the queries are all checked for real.
 * Each test runs in a transaction that is rolled back afterwards.
 */
@DataJpaTest
// Keep our Testcontainers database. By default the slice would try to swap in an in-memory DB.
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void flywaySeedData_isLoaded() {
        assertThat(categoryRepository.count()).isEqualTo(3);
        assertThat(productRepository.count()).isGreaterThanOrEqualTo(10);
    }

    @Test
    void findAll_withCategoryAndSearch_returnsOnlyMatchingProducts() {
        Category books = categoryRepository.findByName("Books").orElseThrow();

        Page<Product> page = productRepository.findAll(
                ProductSpecifications.withFilters(books.getId(), "JAVA"), PageRequest.of(0, 10));

        assertThat(page.getContent())
                .extracting(Product::getName)
                .containsExactly("Java Fundamentals");
    }

    @Test
    void findAll_withoutFilters_isPaginated() {
        Page<Product> page = productRepository.findAll(
                ProductSpecifications.withFilters(null, null), PageRequest.of(0, 4, Sort.by("id")));

        assertThat(page.getContent()).hasSize(4);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(10);
    }

    @Test
    void save_assignsIdCreatedAtAndVersion() {
        Category electronics = categoryRepository.findByName("Electronics").orElseThrow();
        Product product = new Product();
        product.setName("Webcam");
        product.setPrice(new BigDecimal("49.90"));
        product.setStock(7);
        product.setCategory(electronics);

        Product saved = productRepository.saveAndFlush(product);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getVersion()).isZero();
    }
}
