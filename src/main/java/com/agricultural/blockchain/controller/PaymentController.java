package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.payment.PaystackPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    @Autowired
    private PaystackPaymentService paystackPaymentService;
    
    /**
     * Initialize a payment
     */
    @PostMapping("/initialize")
    public ResponseEntity<Map<String, Object>> initializePayment(@RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String walletAddress = (String) request.get("walletAddress");
        Long productId = Long.valueOf(request.get("productId").toString());
        
        Map<String, Object> response = paystackPaymentService.initializePayment(email, amount, walletAddress, productId);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verify a payment
     */
    @GetMapping("/verify/{reference}")
    public ResponseEntity<Map<String, Object>> verifyPayment(@PathVariable String reference) {
        Map<String, Object> response = paystackPaymentService.verifyPayment(reference);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Process a complete payment
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processPayment(@RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String walletAddress = (String) request.get("walletAddress");
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        
        Map<String, Object> response = paystackPaymentService.processPayment(email, amount, walletAddress, productId, quantity);
        return ResponseEntity.ok(response);
    }
}