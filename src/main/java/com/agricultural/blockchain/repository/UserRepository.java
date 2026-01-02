package com.agricultural.blockchain.repository;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByWalletAddress(String walletAddress);
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
    List<User> findByStatus(String status);
    boolean existsByWalletAddress(String walletAddress);
}