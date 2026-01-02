package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.service.BlockchainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/blockchain")
@CrossOrigin(origins = "*")
public class BlockchainController {
    
    @Autowired
    private BlockchainService blockchainService;
    
    /**
     * Record a transaction on the blockchain
     */
    @PostMapping("/record-transaction/{transactionId}")
    public ResponseEntity<Map<String, Object>> recordTransactionOnBlockchain(@PathVariable Long transactionId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String blockchainHash = blockchainService.recordTransactionOnBlockchain(transactionId);
            response.put("success", true);
            response.put("message", "Transaction recorded on blockchain successfully");
            response.put("blockchainHash", blockchainHash);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Verify a transaction on the blockchain
     */
    @GetMapping("/verify-transaction/{blockchainHash}")
    public ResponseEntity<Map<String, Object>> verifyTransactionOnBlockchain(@PathVariable String blockchainHash) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isValid = blockchainService.verifyTransactionOnBlockchain(blockchainHash);
            response.put("success", true);
            response.put("isValid", isValid);
            response.put("blockchainHash", blockchainHash);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get transaction details from blockchain
     */
    @GetMapping("/transaction-details/{blockchainHash}")
    public ResponseEntity<Map<String, Object>> getTransactionDetails(@PathVariable String blockchainHash) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String details = blockchainService.getTransactionDetails(blockchainHash);
            response.put("success", true);
            response.put("details", details);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}