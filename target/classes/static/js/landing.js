// Agrichain Landing Page JavaScript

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

// Register farmer function
async function registerFarmer() {
    const walletAddress = sessionStorage.getItem('walletAddress');
    
    if (!walletAddress) {
        const result = await Swal.fire({
            icon: 'warning',
            title: 'Wallet Not Connected',
            text: 'Please connect your wallet first to register as a farmer',
            showCancelButton: true,
            confirmButtonText: 'Connect Wallet',
            cancelButtonText: 'Cancel',
            confirmButtonColor: '#28a745',
            cancelButtonColor: '#dc3545'
        });

        if (result.isConfirmed) {
            await connectWallet();
        }
        return;
    }

    // Show registration form
    Swal.fire({
        title: 'Farmer Registration',
        html: `
            <div class="text-start">
                <div class="mb-3">
                    <label for="farmerName" class="form-label">Full Name</label>
                    <input type="text" id="farmerName" class="form-control" placeholder="Enter your full name">
                </div>
                <div class="mb-3">
                    <label for="farmerEmail" class="form-label">Email</label>
                    <input type="email" id="farmerEmail" class="form-control" placeholder="Enter your email">
                </div>
                <div class="mb-3">
                    <label for="farmerPhone" class="form-label">Phone Number</label>
                    <input type="tel" id="farmerPhone" class="form-control" placeholder="Enter your phone number">
                </div>
                <div class="mb-3">
                    <label for="farmerLocation" class="form-label">Farm Location</label>
                    <input type="text" id="farmerLocation" class="form-control" placeholder="Enter your farm location">
                </div>
                <div class="mb-3">
                    <label for="farmSize" class="form-label">Farm Size (acres)</label>
                    <input type="text" id="farmSize" class="form-control" placeholder="Enter your farm size">
                </div>
                <div class="mb-3">
                    <label for="farmingType" class="form-label">Farming Type</label>
                    <select id="farmingType" class="form-control">
                        <option value="">Select farming type</option>
                        <option value="Organic">Organic</option>
                        <option value="Conventional">Conventional</option>
                        <option value="Hydroponic">Hydroponic</option>
                        <option value="Aquaponic">Aquaponic</option>
                        <option value="Mixed">Mixed Farming</option>
                    </select>
                </div>
            </div>
        `,
        width: 600,
        confirmButtonText: 'Register',
        confirmButtonColor: '#28a745',
        showCancelButton: true,
        preConfirm: () => {
            const name = document.getElementById('farmerName').value;
            const email = document.getElementById('farmerEmail').value;
            const phone = document.getElementById('farmerPhone').value;
            const location = document.getElementById('farmerLocation').value;
            const farmSize = document.getElementById('farmSize').value;
            const farmingType = document.getElementById('farmingType').value;

            if (!name || !email) {
                Swal.showValidationMessage('Please fill in all required fields');
                return false;
            }

            return {
                name: name,
                email: email,
                phone: phone,
                location: location,
                farmSize: farmSize,
                farmingType: farmingType
            };
        }
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const walletAddress = sessionStorage.getItem('walletAddress');
                const formData = result.value;

                // Call backend API to register farmer
                const response = await fetch('/api/farmer/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({
                        walletAddress: walletAddress,
                        name: formData.name,
                        email: formData.email,
                        phone: formData.phone,
                        location: formData.location,
                        farmSize: formData.farmSize,
                        farmingType: formData.farmingType
                    })
                });

                const data = await response.json();

                if (data.success) {
                    Swal.fire({
                        icon: 'success',
                        title: 'Registration Successful!',
                        text: 'You have been registered as a farmer successfully',
                        confirmButtonColor: '#28a745'
                    });
                } else {
                    Swal.fire({
                        icon: 'error',
                        title: 'Registration Failed',
                        text: data.message || 'Failed to register farmer',
                        confirmButtonColor: '#dc3545'
                    });
                }
            } catch (error) {
                console.error('Error registering farmer:', error);
                Swal.fire({
                    icon: 'error',
                    title: 'Registration Failed',
                    text: 'An error occurred while registering farmer',
                    confirmButtonColor: '#dc3545'
                });
            }
        }
    });
}

// Browse products function
async function browseProducts() {
    try {
        // Redirect to products page
        window.location.href = '/products';
    } catch (error) {
        console.error('Error browsing products:', error);
        Swal.fire({
            icon: 'error',
            title: 'Error',
            text: 'An error occurred while loading products',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Load products from API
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
    }
}

// Display products on the page
function displayProducts(products) {
    const container = document.getElementById('productsContainer');
    container.innerHTML = '';

    products.slice(0, 6).forEach(product => {
        const productCard = document.createElement('div');
        productCard.className = 'col-md-4 mb-4';
        productCard.innerHTML = `
            <div class="card h-100">
                <img src="${product.image || '/images/placeholder-product.jpg'}" class="card-img-top" alt="${product.name}">
                <div class="card-body">
                    <h5 class="card-title">${product.name}</h5>
                    <p class="card-text">${product.description}</p>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="h5 text-primary">$${product.price}/kg</span>
                        <button class="btn btn-primary btn-sm" onclick="buyProduct(${product.id})">
                            Buy Now
                        </button>
                    </div>
                    <div class="mt-2">
                        <small class="text-muted">
                            <i class="fas fa-map-marker-alt me-1"></i>${product.location || 'N/A'} |
                            <i class="fas fa-seedling me-1"></i>${product.category || 'N/A'}
                        </small>
                    </div>
                </div>
            </div>
        `;
        container.appendChild(productCard);
    });
}

// Buy product function
async function buyProduct(productId) {
    const walletAddress = sessionStorage.getItem('walletAddress');
    
    if (!walletAddress) {
        const result = await Swal.fire({
            icon: 'warning',
            title: 'Wallet Not Connected',
            text: 'Please connect your wallet first to purchase products',
            showCancelButton: true,
            confirmButtonText: 'Connect Wallet',
            cancelButtonText: 'Cancel',
            confirmButtonColor: '#28a745',
            cancelButtonColor: '#dc3545'
        });

        if (result.isConfirmed) {
            await connectWallet();
        }
        return;
    }

    try {
        // Get product details
        const response = await fetch(`/api/products/${productId}`);
        const data = await response.json();

        if (data.success) {
            const product = data.product;
            
            // Show purchase confirmation
            const result = await Swal.fire({
                title: `Purchase ${product.name}`,
                html: `
                    <div class="text-start">
                        <p><strong>Price:</strong> $${product.price}/kg</p>
                        <p><strong>Available:</strong> ${product.quantity} kg</p>
                        <div class="mb-3">
                            <label for="quantity" class="form-label">Quantity (kg)</label>
                            <input type="number" id="quantity" class="form-control" min="1" max="${product.quantity}" value="1">
                        </div>
                    </div>
                `,
                showCancelButton: true,
                confirmButtonText: 'Proceed to Payment',
                confirmButtonColor: '#28a745',
                preConfirm: () => {
                    const quantity = document.getElementById('quantity').value;
                    if (!quantity || quantity <= 0 || quantity > product.quantity) {
                        Swal.showValidationMessage('Please enter a valid quantity');
                        return false;
                    }
                    return { quantity: parseInt(quantity) };
                }
            });

            if (result.isConfirmed) {
                // Redirect to payment page
                window.location.href = `/payment?productId=${product.id}&quantity=${result.value.quantity}`;
            }
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: data.message || 'Failed to get product details',
                confirmButtonColor: '#dc3545'
            });
        }
    } catch (error) {
        console.error('Error buying product:', error);
        Swal.fire({
            icon: 'error',
            title: 'Error',
            text: 'An error occurred while processing your purchase',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Initialize the page
document.addEventListener('DOMContentLoaded', function() {
    // Load products on page load
    loadProducts();

    // Set up event listeners
    document.getElementById('connectWalletBtn').addEventListener('click', connectWallet);
    document.getElementById('registerFarmerBtn').addEventListener('click', registerFarmer);
    document.getElementById('browseProductsBtn').addEventListener('click', browseProducts);

    // Check if wallet is already connected from previous session
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (walletAddress) {
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;
    }

    // Smooth scrolling for navigation links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });

    // Animation on scroll
    const observerOptions = {
        root: null,
        rootMargin: '0px',
        threshold: 0.1
    };

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('appear');
            }
        });
    }, observerOptions);

    document.querySelectorAll('.animate-on-scroll').forEach(el => {
        observer.observe(el);
    });
});

// Utility function to format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}

// Utility function to truncate text
function truncateText(text, maxLength) {
    if (text.length <= maxLength) return text;
    return text.substr(0, maxLength) + '...';
}

// Function to handle placeholder images
function setupPlaceholderImages() {
    // Create placeholder images if actual images fail to load
    const images = document.querySelectorAll('img');
    images.forEach(img => {
        img.addEventListener('error', function() {
            // Create a canvas element to generate a placeholder
            const canvas = document.createElement('canvas');
            canvas.width = this.naturalWidth || 400;
            canvas.height = this.naturalHeight || 300;
            
            const ctx = canvas.getContext('2d');
            ctx.fillStyle = '#e9ecef';
            ctx.fillRect(0, 0, canvas.width, canvas.height);
            
            ctx.fillStyle = '#6c757d';
            ctx.font = '16px Arial';
            ctx.textAlign = 'center';
            ctx.fillText('Agrichain Image', canvas.width/2, canvas.height/2);
            
            this.src = canvas.toDataURL();
        });
    });
}

// Initialize placeholder images on page load
setupPlaceholderImages();