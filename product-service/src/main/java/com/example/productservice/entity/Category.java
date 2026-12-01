package com.example.productservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity = a SQLAlchemy model class. It maps to the {@code categories} table, which is
 * created by Flyway (V1__init.sql), not by Hibernate.
 *
 * <p>We use {@code @Getter/@Setter} and not Lombok's {@code @Data} on entities: {@code @Data}
 * generates equals/hashCode/toString over all fields, which misbehaves with lazy-loaded
 * relations and with ids that are only assigned on insert.
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor // JPA requires a no-arg constructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB assigns the id (GENERATED ... AS IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    public Category(String name) {
        this.name = name;
    }
}
