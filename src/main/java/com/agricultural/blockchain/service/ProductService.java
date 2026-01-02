package com.agricultural.blockchain.service;

import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.model.ProductStatus;
import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    private final String uploadDir = "src/main/resources/static/images/products/";
    
    public ProductService() {
        // Create upload directory if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }
    
    /**
     * Create a new product listing
     */
    public Product createProduct(String name, String description, BigDecimal price, Integer quantity, 
                                String category, String variety, String grade, MultipartFile imageFile, 
                                String certification, String location, User farmer) {
        Product product = new Product(name, description, price, quantity, farmer);
        product.setCategory(category);
        product.setVariety(variety);
        product.setGrade(grade);
        product.setCertification(certification);
        product.setLocation(location);
        
        // Save image if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveImage(imageFile);
            product.setImage("/images/products/" + fileName);
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Update an existing product
     */
    public Product updateProduct(Long productId, String name, String description, BigDecimal price, 
                                Integer quantity, String category, String variety, String grade, 
                                MultipartFile imageFile, String certification, String location, 
                                ProductStatus status) {
        Optional<Product> existingProductOpt = productRepository.findById(productId);
        if (!existingProductOpt.isPresent()) {
            throw new RuntimeException("Product not found with id: " + productId);
        }
        
        Product product = existingProductOpt.get();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        product.setVariety(variety);
        product.setGrade(grade);
        product.setCertification(certification);
        product.setLocation(location);
        product.setStatus(status);
        
        // Update image if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveImage(imageFile);
            product.setImage("/images/products/" + fileName);
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Get product by ID
     */
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Get all products
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    /**
     * Get products by farmer
     */
    public List<Product> getProductsByFarmer(User farmer) {
        return productRepository.findByFarmer(farmer);
    }
    
    /**
     * Get products by status
     */
    public List<Product> getProductsByStatus(ProductStatus status) {
        return productRepository.findByStatus(status);
    }
    
    /**
     * Get products by category
     */
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    /**
     * Search products by name
     */
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Delete a product
     */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    /**
     * Save image file to server
     */
    private String saveImage(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }
    
    /**
     * Update product quantity after a sale
     */
    public Product updateProductQuantity(Long productId, Integer newQuantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            throw new RuntimeException("Product not found with id: " + productId);
        }
        
        Product product = productOpt.get();
        product.setQuantity(newQuantity);
        
        // Update status based on quantity
        if (newQuantity <= 0) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        } else {
            product.setStatus(ProductStatus.AVAILABLE);
        }
        
        return productRepository.save(product);
    }
}