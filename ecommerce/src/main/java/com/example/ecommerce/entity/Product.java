package com.example.ecommerce.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity that represents a product in the catalogue.
 *
 * <p>Hibernate maps this class to the {@code product} table in the
 * {@code ecommerce_db} MySQL database. Because
 * {@code spring.jpa.hibernate.ddl-auto=update} is set, the table is created
 * (or new columns are added) automatically at start-up.
 *
 * <p>Lombok generates the boilerplate at compile time:
 * <ul>
 *   <li>{@code @Getter} / {@code @Setter} - getters and setters for every field.</li>
 *   <li>{@code @NoArgsConstructor} - the public no-argument constructor that
 *       JPA and Jackson need to create instances.</li>
 * </ul>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Product {

    /**
     * Primary key. {@link GenerationType#IDENTITY} lets MySQL generate the value
     * with an {@code AUTO_INCREMENT} column, so clients do not send an id when
     * they create a product.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Product name. The service layer uses it to reject duplicate products. */
    private String name;

    /** Unit price of the product. */
    private  double price;

    /** Number of units available in stock. */
    private int stock;

}
