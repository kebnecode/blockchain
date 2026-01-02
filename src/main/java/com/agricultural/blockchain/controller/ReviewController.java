package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.Review;
import com.agricultural.blockchain.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * Create a new review
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createReview(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long productId = Long.valueOf(request.get("productId").toString());
            String reviewerWalletAddress = request.get("walletAddress").toString();
            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = request.get("comment").toString();
            
            // Check if user has already reviewed the product
            if (reviewService.hasUserReviewedProduct(reviewerWalletAddress, productId)) {
                response.put("success", false);
                response.put("message", "You have already reviewed this product");
                return ResponseEntity.badRequest().body(response);
            }
            
            Review review = reviewService.createReview(productId, reviewerWalletAddress, rating, comment);
            
            response.put("success", true);
            response.put("message", "Review created successfully");
            response.put("review", review);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all reviews for a product
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getReviewsByProduct(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Review> reviews = reviewService.getReviewsByProduct(productId);
            double averageRating = reviewService.getProductAverageRating(productId);
            
            response.put("success", true);
            response.put("reviews", reviews);
            response.put("averageRating", averageRating);
            response.put("totalReviews", reviews.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all reviews by a user
     */
    @GetMapping("/user/{walletAddress}")
    public ResponseEntity<Map<String, Object>> getReviewsByReviewer(@PathVariable String walletAddress) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Review> reviews = reviewService.getReviewsByReviewer(walletAddress);
            
            response.put("success", true);
            response.put("reviews", reviews);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all reviews for a farmer
     */
    @GetMapping("/farmer/{walletAddress}")
    public ResponseEntity<Map<String, Object>> getReviewsForFarmer(@PathVariable String walletAddress) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Review> reviews = reviewService.getReviewsForFarmer(walletAddress);
            
            response.put("success", true);
            response.put("reviews", reviews);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}