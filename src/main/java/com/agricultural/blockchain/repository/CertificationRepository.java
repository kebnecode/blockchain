package com.agricultural.blockchain.repository;

import com.agricultural.blockchain.model.Certification;
import com.agricultural.blockchain.model.CertificationStatus;
import com.agricultural.blockchain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByProduct(Product product);
    List<Certification> findByStatus(CertificationStatus status);
    List<Certification> findByProductAndStatus(Product product, CertificationStatus status);
}