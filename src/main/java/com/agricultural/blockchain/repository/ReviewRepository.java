package com.agricultural.blockchain.repository;

import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.model.Review;
import com.agricultural.blockchain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProduct(Product product);
    List<Review> findByReviewer(User reviewer);
    List<Review> findByProductAndReviewer(Product product, User reviewer);
    List<Review> findByFarmer(User farmer);
}