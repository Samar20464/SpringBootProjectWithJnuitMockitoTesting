package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


/**
 * Data-access layer for {@link Product} entities.
 *
 * <p>Spring Data JPA creates the implementation of this interface at runtime,
 * so no class has to implement it. Extending {@link JpaRepository} gives the
 * standard CRUD and paging methods, for example {@code save}, {@code findById},
 * {@code findAll} and {@code deleteById}.
 *
 * <p>The generic parameters are the entity type ({@link Product}) and the type
 * of its primary key ({@link Long}).
 */
public interface ProductRepository extends JpaRepository<Product,Long> {

    /**
     * Derived query method: Spring Data builds the query from the method name.
     * It runs roughly {@code SELECT COUNT(*) > 0 FROM product WHERE name = ?}.
     *
     * @param name the product name to look for (exact match)
     * @return {@code true} if a product with this name is already stored
     */
    boolean existsByName(String name);
}
