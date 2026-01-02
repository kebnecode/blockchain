// Registration Page JavaScript

// Check if MetaMask is installed
function isMetaMaskInstalled() {
    return typeof window.ethereum !== 'undefined';
}

// Connect to MetaMask wallet
async function connectWallet() {
    if (!isMetaMaskInstalled()) {
        Swal.fire({
            icon: 'error',
            title: 'MetaMask Not Found',
            text: 'Please install MetaMask to connect your wallet',
            confirmButtonText: 'Install MetaMask',
            confirmButtonColor: '#28a745'
        }).then((result) => {
            if (result.isConfirmed) {
                window.open('https://metamask.io/download/', '_blank');
            }
        });
        return;
    }

    try {
        // Request account access
        const accounts = await window.ethereum.request({
            method: 'eth_requestAccounts'
        });

        const walletAddress = accounts[0];
        
        // Show success message
        Swal.fire({
            icon: 'success',
            title: 'Wallet Connected!',
            text: `Connected to: ${walletAddress.substring(0, 6)}...${walletAddress.substring(38)}`,
            confirmButtonText: 'Continue',
            confirmButtonColor: '#28a745'
        });

        // Update wallet address field
        document.getElementById('walletAddress').value = walletAddress;
        
        // Update button text to show connected status
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;

        // Store wallet address in session/local storage
        sessionStorage.setItem('walletAddress', walletAddress);
        
        return walletAddress;
    } catch (error) {
        console.error('Error connecting to MetaMask:', error);
        Swal.fire({
            icon: 'error',
            title: 'Connection Failed',
            text: error.message || 'Failed to connect to MetaMask',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Toggle farmer fields based on user type selection
function toggleFarmerFields() {
    const userType = document.getElementById('userType').value;
    const farmerFields = document.getElementById('farmerFields');
    
    if (userType === 'farmer') {
        farmerFields.style.display = 'block';
    } else {
        farmerFields.style.display = 'none';
    }
}

// Handle registration form submission
async function registerUser() {
    const firstName = document.getElementById('firstName').value;
    const lastName = document.getElementById('lastName').value;
    const email = document.getElementById('email').value;
    const walletAddress = document.getElementById('walletAddress').value;
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;
    const userType = document.getElementById('userType').value;
    const phone = document.getElementById('phone').value;
    
    // Validate form fields
    if (!firstName || !lastName || !email || !walletAddress || !password || !userType) {
        Swal.fire({
            icon: 'error',
            title: 'Validation Error',
            text: 'Please fill in all required fields',
            confirmButtonColor: '#dc3545'
        });
        return;
    }
    
    if (password !== confirmPassword) {
        Swal.fire({
            icon: 'error',
            title: 'Password Mismatch',
            text: 'Passwords do not match',
            confirmButtonColor: '#dc3545'
        });
        return;
    }
    
    if (!document.getElementById('terms').checked) {
        Swal.fire({
            icon: 'error',
            title: 'Terms Agreement',
            text: 'Please agree to the terms and conditions',
            confirmButtonColor: '#dc3545'
        });
        return;
    }
    
    // Collect farmer-specific fields if applicable
    let farmLocation = '';
    let farmSize = '';
    let farmingType = '';
    
    if (userType === 'farmer') {
        farmLocation = document.getElementById('farmLocation').value;
        farmSize = document.getElementById('farmSize').value;
        farmingType = document.getElementById('farmingType').value;
    }
    
    try {
        // Register user via API
        const response = await fetch('/api/wallet/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                walletAddress: walletAddress,
                name: `${firstName} ${lastName}`,
                email: email,
                phone: phone,
                location: farmLocation,
                farmSize: farmSize,
                farmingType: farmingType
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            Swal.fire({
                icon: 'success',
                title: 'Registration Successful!',
                text: 'Your account has been created successfully',
                confirmButtonColor: '#28a745'
            }).then(() => {
                // Redirect to login page
                window.location.href = '/login';
            });
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Registration Failed',
                text: data.message || 'Failed to register user',
                confirmButtonColor: '#dc3545'
            });
        }
    } catch (error) {
        console.error('Error registering user:', error);
        Swal.fire({
            icon: 'error',
            title: 'Registration Error',
            text: 'An error occurred during registration',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Initialize the page
document.addEventListener('DOMContentLoaded', function() {
    // Set up event listeners
    document.getElementById('connectWalletBtn').addEventListener('click', connectWallet);
    document.getElementById('userType').addEventListener('change', toggleFarmerFields);
    document.getElementById('registerForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        registerUser();
    });
    
    // Check if wallet is already connected from previous session
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (walletAddress) {
        document.getElementById('walletAddress').value = walletAddress;
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;
    }
});