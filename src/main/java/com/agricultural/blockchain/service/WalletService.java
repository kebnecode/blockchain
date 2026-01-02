package com.agricultural.blockchain.service;

import com.agricultural.blockchain.model.User;
import com.agricultural.blockchain.model.UserRole;
import com.agricultural.blockchain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.Keys;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@Service
public class WalletService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Verify a signature made by a MetaMask wallet
     */
    public boolean verifySignature(String address, String message, String signature) {
        try {
            // Normalize the address
            String normalizedAddress = Numeric.cleanHexPrefix(address).toLowerCase();
            
            // Create the message hash according to Ethereum standards
            String prefix = "\u0019Ethereum Signed Message:\n" + message.length() + message;
            byte[] messageHash = MessageDigest.getInstance("SHA-256").digest(prefix.getBytes());
            
            // Convert signature to r, s, v format
            String sig = Numeric.cleanHexPrefix(signature);
            BigInteger r = Numeric.toBigInt(sig.substring(0, 64));
            BigInteger s = Numeric.toBigInt(sig.substring(64, 128));
            byte v = (byte) (Integer.parseInt(sig.substring(128, 130), 16) - 27);
            
            // Create signature data with correct format
            byte[] rBytes = r.toByteArray();
            byte[] sBytes = s.toByteArray();
            
            // Verify the signature
            BigInteger key = org.web3j.crypto.Sign.signedMessageToKey(messageHash, new org.web3j.crypto.Sign.SignatureData(v, rBytes, sBytes));
            String recoveredAddress = "0x" + Keys.getAddress(key);
            
            return normalizedAddress.equals(recoveredAddress.toLowerCase());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Generate a challenge message for wallet authentication
     */
    public String generateChallenge(String walletAddress) {
        return "Authenticate with wallet: " + walletAddress + " at " + System.currentTimeMillis();
    }
    
    /**
     * Register a new user with wallet address
     */
    public User registerUser(String walletAddress, String name, String email) {
        // Check if user already exists
        if (userRepository.existsByWalletAddress(walletAddress)) {
            throw new RuntimeException("User with this wallet address already exists");
        }
        
        // Create new user
        User user = new User(walletAddress, name, email, UserRole.FARMER);
        return userRepository.save(user);
    }
    
    /**
     * Register a new user with wallet address and additional details
     */
    public User registerUser(String walletAddress, String name, String email, String phone, String location, String farmSize, String farmingType) {
        // Check if user already exists
        if (userRepository.existsByWalletAddress(walletAddress)) {
            throw new RuntimeException("User with this wallet address already exists");
        }
        
        // Create new user
        User user = new User(walletAddress, name, email, UserRole.FARMER);
        user.setPhone(phone);
        user.setLocation(location);
        user.setFarmSize(farmSize);
        user.setFarmingType(farmingType);
        
        return userRepository.save(user);
    }
    
    /**
     * Get user by wallet address
     */
    public Optional<User> getUserByWalletAddress(String walletAddress) {
        return userRepository.findByWalletAddress(walletAddress);
    }
    
    /**
     * Create a new wallet address (for testing purposes)
     */
    public String createNewWallet() {
        try {
            ECKeyPair keyPair = Keys.createEcKeyPair();
            Credentials credentials = Credentials.create(keyPair);
            return credentials.getAddress();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}