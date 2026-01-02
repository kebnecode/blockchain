package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.model.UserRole;
import com.agricultural.blockchain.model.UserStatus;
import com.agricultural.blockchain.service.AdminService;
import com.agricultural.blockchain.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private ProductService productService;
    
    /**
     * Get all users
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        List<User> users = adminService.getAllUsers();
        response.put("success", true);
        response.put("users", users);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get users by role
     */
    @GetMapping("/users/role/{role}")
    public ResponseEntity<Map<String, Object>> getUsersByRole(@PathVariable UserRole role) {
        Map<String, Object> response = new HashMap<>();
        List<User> users = adminService.getUsersByRole(role);
        response.put("success", true);
        response.put("users", users);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get users by status
     */
    @GetMapping("/users/status/{status}")
    public ResponseEntity<Map<String, Object>> getUsersByStatus(@PathVariable String status) {
        Map<String, Object> response = new HashMap<>();
        List<User> users = adminService.getUsersByStatus(status);
        response.put("success", true);
        response.put("users", users);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update user role
     */
    @PutMapping("/users/{userId}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserRole newRole = UserRole.valueOf(request.get("role").toUpperCase());
            User user = adminService.updateUserRole(userId, newRole);
            
            response.put("success", true);
            response.put("message", "User role updated successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update user status
     */
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserStatus newStatus = UserStatus.valueOf(request.get("status").toUpperCase());
            User user = adminService.updateUserStatus(userId, newStatus);
            
            response.put("success", true);
            response.put("message", "User status updated successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Delete user
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            adminService.deleteUser(userId);
            response.put("success", true);
            response.put("message", "User deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update user profile
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> updateUserProfile(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = adminService.updateUserProfile(
                    userId,
                    request.get("name"),
                    request.get("email"),
                    request.get("phone"),
                    request.get("location")
            );
            
            response.put("success", true);
            response.put("message", "User profile updated successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = adminService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            
            response.put("success", true);
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}