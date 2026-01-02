package com.agricultural.blockchain.service;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.model.UserRole;
import com.agricultural.blockchain.model.UserStatus;
import com.agricultural.blockchain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Get users by role
     */
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * Get users by status
     */
    public List<User> getUsersByStatus(String status) {
        return userRepository.findByStatus(status);
    }
    
    /**
     * Update user role
     */
    public User updateUserRole(Long userId, UserRole newRole) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        
        User user = userOpt.get();
        user.setRole(newRole);
        return userRepository.save(user);
    }
    
    /**
     * Update user status
     */
    public User updateUserStatus(Long userId, UserStatus newStatus) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        
        User user = userOpt.get();
        user.setStatus(newStatus);
        return userRepository.save(user);
    }
    
    /**
     * Delete user
     */
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
    
    /**
     * Get user by ID
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Update user profile
     */
    public User updateUserProfile(Long userId, String name, String email, String phone, String location) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        
        User user = userOpt.get();
        if (name != null) user.setName(name);
        if (email != null) user.setEmail(email);
        if (phone != null) user.setPhone(phone);
        if (location != null) user.setLocation(location);
        
        return userRepository.save(user);
    }
}