package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Product repository with custom queries.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Derived query - returns products whose names contain the given string (case-insensitive).
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Finds a product by its SKU.
     */
    @Query("SELECT p FROM Product p WHERE p.sku = :sku")
    List<Product> findBySku(@Param("sku") String sku);

    /**
     * Custom query for counting products with price less than given cents.
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.priceCents < ?1")
    long countByPriceCentsLessThan(long threshold);
}
