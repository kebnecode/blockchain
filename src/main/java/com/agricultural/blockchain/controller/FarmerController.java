package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/farmer")
@CrossOrigin(origins = "*")
public class FarmerController {
    
    @Autowired
    private WalletService walletService;
    
    /**
     * Register a new farmer
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerFarmer(@RequestBody Map<String, String> request) {
        String walletAddress = request.get("walletAddress");
        String name = request.get("name");
        String email = request.get("email");
        String phone = request.get("phone");
        String location = request.get("location");
        String farmSize = request.get("farmSize");
        String farmingType = request.get("farmingType");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check if user already exists
            if (walletService.getUserByWalletAddress(walletAddress).isPresent()) {
                response.put("success", false);
                response.put("message", "User with this wallet address already exists");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Create new user with farmer role
            User user = walletService.registerUser(walletAddress, name, email);
            user.setPhone(phone);
            user.setLocation(location);
            user.setFarmSize(farmSize);
            user.setFarmingType(farmingType);
            
            // Save updated user
            user = walletService.getUserByWalletAddress(walletAddress).get();
            
            response.put("success", true);
            response.put("message", "Farmer registered successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get farmer by wallet address
     */
    @GetMapping("/{walletAddress}")
    public ResponseEntity<Map<String, Object>> getFarmer(@PathVariable String walletAddress) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("Farmer not found with wallet: " + walletAddress));
            
            response.put("success", true);
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update farmer profile
     */
    @PutMapping("/update/{walletAddress}")
    public ResponseEntity<Map<String, Object>> updateFarmer(
            @PathVariable String walletAddress,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = walletService.getUserByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("Farmer not found with wallet: " + walletAddress));
            
            // Update user fields if provided
            if (request.get("name") != null) user.setName(request.get("name"));
            if (request.get("email") != null) user.setEmail(request.get("email"));
            if (request.get("phone") != null) user.setPhone(request.get("phone"));
            if (request.get("location") != null) user.setLocation(request.get("location"));
            if (request.get("farmSize") != null) user.setFarmSize(request.get("farmSize"));
            if (request.get("farmingType") != null) user.setFarmingType(request.get("farmingType"));
            
            // Save updated user
            user = walletService.getUserByWalletAddress(walletAddress).get();
            
            response.put("success", true);
            response.put("message", "Farmer profile updated successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}