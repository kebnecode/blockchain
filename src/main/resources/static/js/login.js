// Login Page JavaScript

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

// Wallet login function
async function walletLogin() {
    const walletAddress = await connectWallet();
    
    if (walletAddress) {
        // Generate a challenge message for wallet authentication
        try {
            const response = await fetch(`/api/wallet/challenge/${walletAddress}`);
            const data = await response.json();
            
            if (data.challenge) {
                // Sign the challenge with MetaMask
                const signature = await window.ethereum.request({
                    method: 'personal_sign',
                    params: [data.challenge, walletAddress]
                });
                
                // Verify the signature
                const verifyResponse = await fetch('/api/wallet/authenticate', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({
                        walletAddress: walletAddress,
                        message: data.challenge,
                        signature: signature
                    })
                });
                
                const verifyData = await verifyResponse.json();
                
                if (verifyData.success) {
                    Swal.fire({
                        icon: 'success',
                        title: 'Login Successful!',
                        text: 'You have been logged in successfully',
                        confirmButtonColor: '#28a745'
                    }).then(() => {
                        // Redirect to dashboard or home page
                        window.location.href = '/dashboard';
                    });
                } else {
                    Swal.fire({
                        icon: 'error',
                        title: 'Login Failed',
                        text: verifyData.message || 'Authentication failed',
                        confirmButtonColor: '#dc3545'
                    });
                }
            }
        } catch (error) {
            console.error('Error during wallet login:', error);
            Swal.fire({
                icon: 'error',
                title: 'Login Error',
                text: 'An error occurred during wallet authentication',
                confirmButtonColor: '#dc3545'
            });
        }
    }
}

// Handle login form submission
document.addEventListener('DOMContentLoaded', function() {
    // Set up event listeners
    document.getElementById('connectWalletBtn').addEventListener('click', connectWallet);
    document.getElementById('walletLoginBtn').addEventListener('click', walletLogin);
    
    // Handle form submission
    document.getElementById('loginForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        
        const walletAddress = document.getElementById('walletAddress').value;
        const password = document.getElementById('password').value;
        
        // For now, we'll simulate a login process
        // In a real implementation, you would send credentials to the server
        Swal.fire({
            icon: 'info',
            title: 'Login Attempt',
            text: 'In a full implementation, credentials would be verified against the database',
            confirmButtonColor: '#28a745'
        });
    });
    
    // Check if wallet is already connected from previous session
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (walletAddress) {
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;
    }
});