
package com.ishwar.nursery.Repo;

import com.ishwar.nursery.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepo extends JpaRepository<Product, Long> {

    Optional<Product> findById(Long id);

    List<Product> findByProduct(String product);

    // Filter products by product and dcategory
    List<Product> findByProductAndDcategory(String product, String dcategory);
}
