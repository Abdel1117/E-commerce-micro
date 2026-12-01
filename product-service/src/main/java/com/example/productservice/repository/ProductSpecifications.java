package com.example.productservice.repository;

import com.example.productservice.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Reusable WHERE-clause fragments. Comparable to building a SQLAlchemy query step by step:
 * <pre>
 *   q = select(Product)
 *   if category_id: q = q.where(Product.category_id == category_id)
 *   if search:      q = q.where(Product.name.ilike(f"%{search}%"))
 * </pre>
 */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> inCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    /** Case-insensitive match on name or description. */
    public static Specification<Product> matches(String search) {
        String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("description")), pattern));
    }

    /** Combines only the filters that were actually provided. */
    public static Specification<Product> withFilters(Long categoryId, String search) {
        Specification<Product> spec = Specification.unrestricted();
        if (categoryId != null) {
            spec = spec.and(inCategory(categoryId));
        }
        if (search != null && !search.isBlank()) {
            spec = spec.and(matches(search));
        }
        return spec;
    }
}
