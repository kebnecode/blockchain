package com.agricultural.blockchain.repository;

import com.agricultural.blockchain.model.Transaction;
import com.agricultural.blockchain.model.TransactionStatus;
import com.agricultural.blockchain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByBuyer(User buyer);
    List<Transaction> findByFarmer(User farmer);
    List<Transaction> findByStatus(TransactionStatus status);
    List<Transaction> findByBuyerAndStatus(User buyer, TransactionStatus status);
    List<Transaction> findByFarmerAndStatus(User farmer, TransactionStatus status);
    Optional<Transaction> findByPaymentReference(String paymentReference);
}