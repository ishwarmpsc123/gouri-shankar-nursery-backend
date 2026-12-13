
package com.ishwar.nursery.Controllers;

import com.ishwar.nursery.Services.ProductService;
import com.ishwar.nursery.dtos.ProductDtos;
import com.ishwar.nursery.entities.Product;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/addProduct")
    public String addPlant(@RequestBody ProductDtos productDtos) {
        return productService.addPlant(productDtos);
    }

    @GetMapping("/plant/all")
    public List<Product> getPlants() {
        return productService.getPlants();
    }

    @GetMapping("/seed/all")
    public List<Product> getSeeds() {
        return productService.getSeeds();
    }

    @GetMapping("/pot/all")
    public List<Product> getPots() {
        return productService.getPots();
    }

    @GetMapping("/fertilizer/all")
    public List<Product> getFertilizers() {
        return productService.getFertilizers();
    }

    @GetMapping("/gardenTools/all")
    public List<Product> getGardenTools() {
        return productService.getGardenTools();
    }

    @GetMapping("/pestControl/all")
    public List<Product> getPestControl() {
        return productService.getPestControl();
    }

    @GetMapping("/filter")
    public List<Product> getProductsByDcategory(
            @RequestParam String product,
            @RequestParam String dcategory) {

        return productService.getProductsByDcategory(
                product,
                dcategory
        );
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Decrease product stock
    @PostMapping("/{id}/decrease-stock")
    public String decreaseStock(
            @PathVariable Long id,
            @RequestParam Long quantity) {

        boolean updated =
                productService.decreaseStock(id, quantity);

        if (!updated) {
            throw new RuntimeException(
                    "Insufficient stock or invalid product"
            );
        }

        return "Stock updated successfully";
    }
}
