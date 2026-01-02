package com.agricultural.blockchain.payment;

import com.agricultural.blockchain.model.*;
import com.agricultural.blockchain.repository.TransactionRepository;
import com.agricultural.blockchain.service.ProductService;
import com.agricultural.blockchain.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaystackPaymentService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private WalletService walletService;
    
    @Value("${paystack.secret.key}")
    private String paystackSecretKey;
    
    public PaystackPaymentService() {
        // Note: In a real implementation, you would initialize Paystack SDK
        // For now, we'll simulate the payment process
    }
    
    /**
     * Initialize a payment with Paystack
     */
    public Map<String, Object> initializePayment(String email, BigDecimal amount, String walletAddress, Long productId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get user and product
            User buyer = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("Buyer not found"));
            
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Create a transaction record
            com.agricultural.blockchain.model.Transaction transaction = 
                new com.agricultural.blockchain.model.Transaction(
                    product, product.getFarmer(), buyer, amount, 1
                );
            
            // Generate transaction ID
            String transactionId = "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            transaction.setTransactionId(transactionId);
            transaction.setPaymentMethod(PaymentMethod.PAYSTACK);
            
            // In a real implementation, you would call Paystack API here
            // For simulation purposes, we'll return a mock response
            transaction = transactionRepository.save(transaction);
            
            response.put("status", true);
            response.put("message", "Payment initialized successfully");
            response.put("data", Map.of(
                "transaction_id", transactionId,
                "amount", amount,
                "currency", "NGN",
                "reference", transactionId,
                "buyer", buyer,
                "product", product
            ));
            
        } catch (Exception e) {
            response.put("status", false);
            response.put("message", e.getMessage());
        }
        
        return response;
    }
    
    /**
     * Verify a payment with Paystack
     */
    public Map<String, Object> verifyPayment(String reference) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // In a real implementation, you would call Paystack API to verify the transaction
            // For simulation, we'll find the transaction by reference and update its status
            Optional<com.agricultural.blockchain.model.Transaction> transactionOpt = 
                transactionRepository.findByPaymentReference(reference);
            
            if (transactionOpt.isPresent()) {
                com.agricultural.blockchain.model.Transaction transaction = transactionOpt.get();
                
                // Update transaction status to completed
                transaction.setStatus(TransactionStatus.COMPLETED);
                transaction.setUpdatedAt(LocalDateTime.now());
                
                // Update product quantity
                Product product = transaction.getProduct();
                Integer newQuantity = product.getQuantity() - transaction.getQuantity();
                productService.updateProductQuantity(product.getId(), newQuantity);
                
                transaction = transactionRepository.save(transaction);
                
                response.put("status", true);
                response.put("message", "Payment verified successfully");
                response.put("data", transaction);
            } else {
                response.put("status", false);
                response.put("message", "Transaction not found");
            }
            
        } catch (Exception e) {
            response.put("status", false);
            response.put("message", e.getMessage());
        }
        
        return response;
    }
    
    /**
     * Process a complete payment flow
     */
    public Map<String, Object> processPayment(String email, BigDecimal amount, String walletAddress, Long productId, Integer quantity) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get user and product
            User buyer = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("Buyer not found"));
            
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Check if enough quantity is available
            if (product.getQuantity() < quantity) {
                throw new RuntimeException("Insufficient quantity available. Requested: " + quantity + ", Available: " + product.getQuantity());
            }
            
            // Calculate total amount
            BigDecimal totalAmount = amount.multiply(new BigDecimal(quantity));
            
            // Create transaction
            com.agricultural.blockchain.model.Transaction transaction = 
                new com.agricultural.blockchain.model.Transaction(
                    product, product.getFarmer(), buyer, totalAmount, quantity
                );
            
            // Generate transaction ID
            String transactionId = "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            transaction.setTransactionId(transactionId);
            transaction.setPaymentMethod(PaymentMethod.PAYSTACK);
            transaction.setPaymentReference(transactionId);
            
            // Save transaction
            transaction = transactionRepository.save(transaction);
            
            // In a real implementation, you would redirect to Paystack payment page
            // For simulation, we'll return the transaction details
            response.put("status", true);
            response.put("message", "Payment processed successfully");
            response.put("data", Map.of(
                "transaction_id", transactionId,
                "amount", totalAmount,
                "currency", "NGN",
                "reference", transactionId,
                "buyer", buyer,
                "product", product,
                "quantity", quantity
            ));
            
        } catch (Exception e) {
            response.put("status", false);
            response.put("message", e.getMessage());
        }
        
        return response;
    }
}