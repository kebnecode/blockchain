package com.agricultural.blockchain.repository;

import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.model.ProductStatus;
import com.agricultural.blockchain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByFarmer(User farmer);
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByCategory(String category);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByFarmerAndStatus(User farmer, ProductStatus status);
}