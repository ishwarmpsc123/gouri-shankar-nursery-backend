
package com.ishwar.nursery.Repo;

import com.ishwar.nursery.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProductRepo extends JpaRepository<Product, Long> {

    List<Product> findByProduct(String product);

    List<Product> findByProductAndDcategory(
            String product,
            String dcategory
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE product
        SET stock = CAST(stock AS UNSIGNED) - :quantity
        WHERE id = :productId
        AND stock REGEXP '^[0-9]+$'
        AND CAST(stock AS UNSIGNED) >= :quantity
        """, nativeQuery = true)
    int decreaseStock(
            @Param("productId") Long productId,
            @Param("quantity") Long quantity
    );
}
