package com.agricultural.blockchain.service;

import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.model.Review;
import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.repository.ProductRepository;
import com.agricultural.blockchain.repository.ReviewRepository;
import com.agricultural.blockchain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Create a new review
     */
    public Review createReview(Long productId, String reviewerWalletAddress, Integer rating, String comment) {
        // Get product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        // Get reviewer
        User reviewer = userRepository.findByWalletAddress(reviewerWalletAddress)
                .orElseThrow(() -> new RuntimeException("Reviewer not found with wallet: " + reviewerWalletAddress));
        
        // Get farmer (product owner)
        User farmer = product.getFarmer();
        
        // Create review
        Review review = new Review(product, reviewer, farmer, rating, comment);
        
        // Save review
        review = reviewRepository.save(review);
        
        // Update product average rating
        updateProductAverageRating(productId);
        
        return review;
    }
    
    /**
     * Get all reviews for a product
     */
    public List<Review> getReviewsByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        return reviewRepository.findByProduct(product);
    }
    
    /**
     * Get all reviews by a user
     */
    public List<Review> getReviewsByReviewer(String walletAddress) {
        User reviewer = userRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("User not found with wallet: " + walletAddress));
        
        return reviewRepository.findByReviewer(reviewer);
    }
    
    /**
     * Get all reviews for a farmer's products
     */
    public List<Review> getReviewsForFarmer(String walletAddress) {
        User farmer = userRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("Farmer not found with wallet: " + walletAddress));
        
        return reviewRepository.findByFarmer(farmer);
    }
    
    /**
     * Get average rating for a product
     */
    public double getProductAverageRating(Long productId) {
        List<Review> reviews = getReviewsByProduct(productId);
        
        if (reviews.isEmpty()) {
            return 0.0;
        }
        
        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        
        return sum / reviews.size();
    }
    
    /**
     * Update product average rating
     */
    private void updateProductAverageRating(Long productId) {
        double averageRating = getProductAverageRating(productId);
        // In a real implementation, you would update the product's average rating field
        // For now, we'll just log it
        System.out.println("Product " + productId + " average rating: " + averageRating);
    }
    
    /**
     * Check if user has already reviewed a product
     */
    public boolean hasUserReviewedProduct(String walletAddress, Long productId) {
        User reviewer = userRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("User not found with wallet: " + walletAddress));
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        List<Review> existingReviews = reviewRepository.findByProductAndReviewer(product, reviewer);
        return !existingReviews.isEmpty();
    }
}