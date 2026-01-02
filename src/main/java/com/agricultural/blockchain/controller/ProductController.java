package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.model.ProductStatus;
import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.service.ProductService;
import com.agricultural.blockchain.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private WalletService walletService;
    
    /**
     * Create a new product listing
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal price,
            @RequestParam Integer quantity,
            @RequestParam String category,
            @RequestParam(required = false) String variety,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) String certification,
            @RequestParam String location,
            @RequestParam String walletAddress) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get user by wallet address
            User farmer = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("User not found with wallet: " + walletAddress));
            
            // Create product
            Product product = productService.createProduct(
                    name, description, price, quantity, category, 
                    variety, grade, image, certification, location, farmer);
            
            response.put("success", true);
            response.put("message", "Product created successfully");
            response.put("product", product);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all products
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProducts() {
        Map<String, Object> response = new HashMap<>();
        List<Product> products = productService.getAllProducts();
        response.put("success", true);
        response.put("products", products);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Product product = productService.getProductById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
            
            response.put("success", true);
            response.put("product", product);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get products by farmer
     */
    @GetMapping("/farmer/{walletAddress}")
    public ResponseEntity<Map<String, Object>> getProductsByFarmer(@PathVariable String walletAddress) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User farmer = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("User not found with wallet: " + walletAddress));
            
            List<Product> products = productService.getProductsByFarmer(farmer);
            response.put("success", true);
            response.put("products", products);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get products by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getProductsByCategory(@PathVariable String category) {
        Map<String, Object> response = new HashMap<>();
        List<Product> products = productService.getProductsByCategory(category);
        response.put("success", true);
        response.put("products", products);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Search products by name
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchProducts(@RequestParam String name) {
        Map<String, Object> response = new HashMap<>();
        List<Product> products = productService.searchProductsByName(name);
        response.put("success", true);
        response.put("products", products);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update a product
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal price,
            @RequestParam Integer quantity,
            @RequestParam String category,
            @RequestParam(required = false) String variety,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) String certification,
            @RequestParam String location,
            @RequestParam ProductStatus status) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Product product = productService.updateProduct(
                    id, name, description, price, quantity, category, 
                    variety, grade, image, certification, location, status);
            
            response.put("success", true);
            response.put("message", "Product updated successfully");
            response.put("product", product);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Delete a product
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            productService.deleteProduct(id);
            response.put("success", true);
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}