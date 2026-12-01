
package com.ishwar.nursery.Services;

import com.ishwar.nursery.Repo.ProductRepo;
import com.ishwar.nursery.dtos.ProductDtos;
import com.ishwar.nursery.entities.Product;
import org.springframework.stereotype.Service;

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

    // Get All Plants
    public List<Product> getPlants() {
        return productRepo.findByProduct("plant");
    }

    // Get All Seeds
    public List<Product> getSeeds() {
        return productRepo.findByProduct("seed");
    }

    // Get All Pots
    public List<Product> getPots() {
        return productRepo.findByProduct("pot");
    }

    // Get All Fertilizers
    public List<Product> getFertilizers() {
        return productRepo.findByProduct("fertilizer");
    }

    // Get All Garden Tools
    public List<Product> getGardenTools() {
        return productRepo.findByProduct("gardenTools");
    }

    // Get All Pest Control
    public List<Product> getPestControl() {
        return productRepo.findByProduct("pestControl");
    }

    // Reusable Filter By Product and Dcategory
    public List<Product> getProductsByDcategory(String product, String dcategory) {
        return productRepo.findByProductAndDcategory(product, dcategory);
    }

    // Delete Product
    public String deleteProduct(Long id) {

        Optional<Product> product = productRepo.findById(id);

        if (product.isPresent()) {
            productRepo.deleteById(id);
            return "product deleted successfully";
        } else {
            return "product not found";
        }
    }

    // Get Product By ID
    public Product getProductById(Long id) {

        return productRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with id: " + id)
                );
    }
}
