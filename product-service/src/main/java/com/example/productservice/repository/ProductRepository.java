package com.example.productservice.repository;

import com.example.productservice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * {@code JpaSpecificationExecutor} adds findAll(Specification, Pageable): dynamic WHERE
 * clauses built in code (see {@link ProductSpecifications}), handy for optional filters.
 */
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /**
     * Same method as the inherited one, plus {@code @EntityGraph}: fetch the category in the
     * same SQL query (a JOIN). Without it, listing 20 products would run 1 + 20 queries
     * (the classic "N+1" problem) when the DTO mapping reads category.name.
     */
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);
}
