package com.agricultural.blockchain.controller;

import com.agricultural.blockchain.model.Certification;
import com.agricultural.blockchain.model.CertificationStatus;
import com.agricultural.blockchain.service.CertificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certifications")
@CrossOrigin(origins = "*")
public class CertificationController {
    
    @Autowired
    private CertificationService certificationService;
    
    /**
     * Request a new certification for a product
     */
    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> requestCertification(
            @RequestParam Long productId,
            @RequestParam String certificationName,
            @RequestParam String issuingAuthority,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile document) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Certification certification = certificationService.requestCertification(
                    productId, certificationName, issuingAuthority, description, document);
            
            response.put("success", true);
            response.put("message", "Certification request submitted successfully");
            response.put("certification", certification);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all certifications for a product
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getCertificationsByProduct(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Certification> certifications = certificationService.getCertificationsByProduct(productId);
            boolean isCertified = certificationService.isProductCertified(productId);
            
            response.put("success", true);
            response.put("certifications", certifications);
            response.put("isCertified", isCertified);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all certifications by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getCertificationsByStatus(@PathVariable CertificationStatus status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Certification> certifications = certificationService.getCertificationsByStatus(status);
            
            response.put("success", true);
            response.put("certifications", certifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update certification status (admin only)
     */
    @PutMapping("/{certificationId}/status")
    public ResponseEntity<Map<String, Object>> updateCertificationStatus(
            @PathVariable Long certificationId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            CertificationStatus newStatus = CertificationStatus.valueOf(request.get("status").toUpperCase());
            Certification certification = certificationService.updateCertificationStatus(certificationId, newStatus);
            
            response.put("success", true);
            response.put("message", "Certification status updated successfully");
            response.put("certification", certification);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get certification by ID
     */
    @GetMapping("/{certificationId}")
    public ResponseEntity<Map<String, Object>> getCertificationById(@PathVariable Long certificationId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Certification certification = certificationService.getCertificationById(certificationId)
                    .orElseThrow(() -> new RuntimeException("Certification not found with id: " + certificationId));
            
            response.put("success", true);
            response.put("certification", certification);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}