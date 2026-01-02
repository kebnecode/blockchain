// Products Page JavaScript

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

// Load products from the API
async function loadProducts() {
    try {
        const response = await fetch('/api/products');
        const data = await response.json();
        
        if (data.success && data.products) {
            displayProducts(data.products);
        } else {
            console.error('Failed to load products:', data.message);
        }
    } catch (error) {
        console.error('Error loading products:', error);
        Swal.fire({
            icon: 'error',
            title: 'Error',
            text: 'Failed to load products',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Display products in the UI
function displayProducts(products) {
    const container = document.getElementById('productsContainer');
    
    if (products.length === 0) {
        container.innerHTML = `
            <div class="col-12 text-center">
                <i class="fas fa-box-open fa-3x text-muted mb-3"></i>
                <h4>No products available</h4>
                <p>Check back later for new products</p>
            </div>
        `;
        return;
    }
    
    let productsHTML = '';
    
    products.forEach(product => {
        productsHTML += `
            <div class="col-md-4 mb-4">
                <div class="card h-100">
                    <img src="${product.image || '/images/placeholder-product.jpg'}" class="card-img-top" alt="${product.name}">
                    <div class="card-body">
                        <h5 class="card-title">${product.name}</h5>
                        <p class="card-text">${product.description}</p>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="h5 text-primary">${product.price ? '$' + product.price + '/kg' : 'Price not available'}</span>
                            <button class="btn btn-primary btn-sm" onclick="buyProduct(${product.id})">Buy Now</button>
                        </div>
                    </div>
                </div>
            </div>
        `;
    });
    
    container.innerHTML = productsHTML;
}

// Handle product purchase
async function buyProduct(productId) {
    const walletAddress = sessionStorage.getItem('walletAddress');
    
    if (!walletAddress) {
        Swal.fire({
            icon: 'warning',
            title: 'Wallet Required',
            text: 'Please connect your wallet to make a purchase',
            confirmButtonColor: '#007bff'
        });
        return;
    }
    
    // In a real implementation, this would initiate a purchase transaction
    // For now, we'll just show a confirmation
    Swal.fire({
        icon: 'info',
        title: 'Purchase Initiated',
        text: 'In a full implementation, this would initiate a blockchain transaction',
        confirmButtonColor: '#28a745'
    });
}

// Initialize the page
document.addEventListener('DOMContentLoaded', function() {
    // Set up event listeners
    document.getElementById('connectWalletBtn').addEventListener('click', connectWallet);
    
    // Load products
    loadProducts();
    
    // Check if wallet is already connected from previous session
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (walletAddress) {
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;
    }
});