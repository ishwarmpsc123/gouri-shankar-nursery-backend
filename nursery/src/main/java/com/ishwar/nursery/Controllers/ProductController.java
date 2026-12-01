package com.ishwar.nursery.Controllers;

import com.ishwar.nursery.Services.ProductService;
import com.ishwar.nursery.dtos.ProductDtos;
import com.ishwar.nursery.entities.Product;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("product")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "https://gouri-shankar-nursery-frontend-71k3.vercel.app"
})
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Add Product
    @PostMapping("addProduct")
    public String addPlant(@RequestBody ProductDtos productDtos) {
        return productService.addPlant(productDtos);
    }

    // Get All Plants
    @GetMapping("/plant/all")
    public List<Product> getPlants() {
        return productService.getPlants();
    }

    // Get All Seeds
    @GetMapping("/seed/all")
    public List<Product> getSeeds() {
        return productService.getSeeds();
    }

    // Get All Pots
    @GetMapping("/pot/all")
    public List<Product> getPots() {
        return productService.getPots();
    }

    // Get All Fertilizers
    @GetMapping("/fertilizer/all")
    public List<Product> getFertilizers() {
        return productService.getFertilizers();
    }

    // Get All Garden Tools
    @GetMapping("/gardenTools/all")
    public List<Product> getGardenTools() {
        return productService.getGardenTools();
    }

    // Get All Pest Control
    @GetMapping("/pestControl/all")
    public List<Product> getPestControl() {
        return productService.getPestControl();
    }

    // Reusable Filter API
    @GetMapping("/filter")
    public List<Product> getProductsByDcategory(
            @RequestParam String product,
            @RequestParam String dcategory) {

        return productService.getProductsByDcategory(product, dcategory);
    }

    // Delete Product
    @DeleteMapping("delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    // Get Product By ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }
}