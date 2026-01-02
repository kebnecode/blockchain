package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class WalletController {
    
    @Autowired
    private WalletService walletService;
    
    /**
     * Generate a challenge message for wallet authentication
     */
    @GetMapping("/challenge/{walletAddress}")
    public ResponseEntity<Map<String, String>> getChallenge(@PathVariable String walletAddress) {
        Map<String, String> response = new HashMap<>();
        String challenge = walletService.generateChallenge(walletAddress);
        response.put("challenge", challenge);
        response.put("walletAddress", walletAddress);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Authenticate user with wallet signature
     */
    @PostMapping("/authenticate")
    public ResponseEntity<Map<String, Object>> authenticate(@RequestBody Map<String, String> request) {
        String walletAddress = request.get("walletAddress");
        String message = request.get("message");
        String signature = request.get("signature");
        
        Map<String, Object> response = new HashMap<>();
        
        // Verify the signature
        boolean isValid = walletService.verifySignature(walletAddress, message, signature);
        
        if (isValid) {
            // Check if user exists, if not create a new one
            User user = walletService.getUserByWalletAddress(walletAddress)
                    .orElse(null);
            
            if (user == null) {
                // Create a new user (you might want to collect additional info)
                user = walletService.registerUser(walletAddress, "Farmer " + walletAddress.substring(0, 8), null);
            }
            
            response.put("success", true);
            response.put("message", "Authentication successful");
            response.put("user", user);
        } else {
            response.put("success", false);
            response.put("message", "Invalid signature");
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Register a new user with wallet
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> request) {
        String walletAddress = request.get("walletAddress");
        String name = request.get("name");
        String email = request.get("email");
        String phone = request.getOrDefault("phone", null);
        String location = request.getOrDefault("location", null);
        String farmSize = request.getOrDefault("farmSize", null);
        String farmingType = request.getOrDefault("farmingType", null);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = walletService.registerUser(walletAddress, name, email, phone, location, farmSize, farmingType);
            response.put("success", true);
            response.put("message", "User registered successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}