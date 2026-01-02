package com.agricultural.blockchain.service;

import com.agricultural.blockchain.model.Certification;
import com.agricultural.blockchain.model.CertificationStatus;
import com.agricultural.blockchain.model.Product;
import com.agricultural.blockchain.repository.CertificationRepository;
import com.agricultural.blockchain.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CertificationService {
    
    @Autowired
    private CertificationRepository certificationRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private BlockchainService blockchainService;
    
    private final String uploadDir = "src/main/resources/static/documents/certifications/";
    
    public CertificationService() {
        // Create upload directory if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }
    
    /**
     * Request a new certification for a product
     */
    public Certification requestCertification(Long productId, String certificationName, String issuingAuthority, 
                                           String description, MultipartFile document) {
        // Get product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        // Create certification
        Certification certification = new Certification(product, certificationName, issuingAuthority);
        certification.setDescription(description);
        
        // Save document if provided
        if (document != null && !document.isEmpty()) {
            String fileName = saveDocument(document);
            certification.setDocumentPath("/documents/certifications/" + fileName);
        }
        
        // Save certification
        certification = certificationRepository.save(certification);
        
        return certification;
    }
    
    /**
     * Get all certifications for a product
     */
    public List<Certification> getCertificationsByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        return certificationRepository.findByProduct(product);
    }
    
    /**
     * Get all certifications by status
     */
    public List<Certification> getCertificationsByStatus(CertificationStatus status) {
        return certificationRepository.findByStatus(status);
    }
    
    /**
     * Update certification status (typically done by admin)
     */
    public Certification updateCertificationStatus(Long certificationId, CertificationStatus newStatus) {
        Optional<Certification> certificationOpt = certificationRepository.findById(certificationId);
        if (!certificationOpt.isPresent()) {
            throw new RuntimeException("Certification not found with id: " + certificationId);
        }
        
        Certification certification = certificationOpt.get();
        certification.setStatus(newStatus);
        
        // If certification is verified, record on blockchain
        if (newStatus == CertificationStatus.VERIFIED) {
            String blockchainHash = blockchainService.recordTransactionOnBlockchain(0L); // Adjust as needed
            certification.setBlockchainHash(blockchainHash);
        }
        
        return certificationRepository.save(certification);
    }
    
    /**
     * Save document file to server
     */
    private String saveDocument(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save document: " + e.getMessage());
        }
    }
    
    /**
     * Get certification by ID
     */
    public Optional<Certification> getCertificationById(Long id) {
        return certificationRepository.findById(id);
    }
    
    /**
     * Verify if a product is certified
     */
    public boolean isProductCertified(Long productId) {
        List<Certification> certifications = getCertificationsByProduct(productId);
        return certifications.stream()
                .anyMatch(cert -> cert.getStatus() == CertificationStatus.VERIFIED);
    }
}