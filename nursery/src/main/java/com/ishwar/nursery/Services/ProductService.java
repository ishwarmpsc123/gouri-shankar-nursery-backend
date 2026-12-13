
package com.ishwar.nursery.Services;

import com.ishwar.nursery.Repo.ProductRepo;
import com.ishwar.nursery.dtos.ProductDtos;
import com.ishwar.nursery.entities.Product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepo productRepo;

    public ProductService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    // Add Product
    public String addPlant(ProductDtos productDtos) {

        Product product = new Product();

        product.setName(productDtos.getName());
        product.setDescription(productDtos.getDescription());
        product.setImage(productDtos.getImage());
        product.setPrice(productDtos.getPrice());
        product.setStock(productDtos.getStock());
        product.setProduct(productDtos.getProduct());
        product.setCategory(productDtos.getCategory());
        product.setDiscount(productDtos.getDiscount());
        product.setTipInfo(productDtos.getTipInfo());
        product.setDcategory(productDtos.getDcategory());

        productRepo.save(product);

        return "product added successfully";
    }

    public List<Product> getPlants() {
        return productRepo.findByProduct("plant");
    }

    public List<Product> getSeeds() {
        return productRepo.findByProduct("seed");
    }

    public List<Product> getPots() {
        return productRepo.findByProduct("pot");
    }

    public List<Product> getFertilizers() {
        return productRepo.findByProduct("fertilizer");
    }

    public List<Product> getGardenTools() {
        return productRepo.findByProduct("gardenTools");
    }

    public List<Product> getPestControl() {
        return productRepo.findByProduct("pestControl");
    }

    public List<Product> getProductsByDcategory(
            String product,
            String dcategory) {

        return productRepo.findByProductAndDcategory(
                product,
                dcategory
        );
    }

    public String deleteProduct(Long id) {

        Optional<Product> product = productRepo.findById(id);

        if (product.isPresent()) {
            productRepo.deleteById(id);
            return "product deleted successfully";
        }

        return "product not found";
    }

    public Product getProductById(Long id) {

        return productRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found with id: " + id
                        )
                );
    }

    // Atomically decrease stock
    @Transactional
    public boolean decreaseStock(Long productId, Long quantity) {

        if (productId == null || productId <= 0
                || quantity == null || quantity <= 0) {
            return false;
        }

        return productRepo.decreaseStock(
                productId,
                quantity
        ) == 1;
    }
}
