// Farmer Dashboard JavaScript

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

        // Update wallet address display
        document.getElementById('walletAddressDisplay').textContent = walletAddress;
        
        // Store wallet address in session/local storage
        sessionStorage.setItem('walletAddress', walletAddress);
        
        // Load farmer data
        loadFarmerData(walletAddress);
        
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

// Load farmer data
async function loadFarmerData(walletAddress) {
    try {
        // Load farmer's products
        loadFarmerProducts(walletAddress);
        
        // Load sales overview
        loadSalesOverview(walletAddress);
    } catch (error) {
        console.error('Error loading farmer data:', error);
    }
}

// Load farmer's products
async function loadFarmerProducts(walletAddress) {
    try {
        const response = await fetch(`/api/products/farmer/${walletAddress}`);
        const data = await response.json();

        if (data.success) {
            displayProducts(data.products);
        } else {
            console.error('Failed to load products:', data.message);
        }
    } catch (error) {
        console.error('Error loading farmer products:', error);
    }
}

// Load sales overview
async function loadSalesOverview(walletAddress) {
    try {
        // In a real implementation, you would fetch sales data
        // For now, we'll simulate the data
        document.getElementById('totalSales').textContent = '$0.00';
        document.getElementById('totalProducts').textContent = '0';
    } catch (error) {
        console.error('Error loading sales overview:', error);
    }
}

// Display products in the table
function displayProducts(products) {
    const tbody = document.getElementById('productsTableBody');
    tbody.innerHTML = '';

    if (products && products.length > 0) {
        products.forEach(product => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>
                    <div class="d-flex align-items-center">
                        <img src="${product.image || '/images/placeholder-product.jpg'}" 
                             alt="${product.name}" 
                             class="me-3" 
                             style="width: 50px; height: 50px; object-fit: cover; border-radius: 5px;"
                             onerror="this.src='/images/placeholder-product.jpg'">
                        <div>
                            <div class="fw-bold">${product.name}</div>
                            <small class="text-muted">${truncateText(product.description, 50)}</small>
                        </div>
                    </div>
                </td>
                <td>$${product.price}/kg</td>
                <td>${product.quantity} kg</td>
                <td><span class="badge bg-${getProductStatusColor(product.status)}">${product.status}</span></td>
                <td>${product.category || 'N/A'}</td>
                <td>
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="editProduct(${product.id})">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="deleteProduct(${product.id})">
                        <i class="fas fa-trash"></i>
                    </button>
                </td>
            `;
            tbody.appendChild(row);
        });
    } else {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td colspan="6" class="text-center">No products found</td>
        `;
        tbody.appendChild(row);
    }
}

// Get color for product status badge
function getProductStatusColor(status) {
    switch (status) {
        case 'AVAILABLE':
            return 'success';
        case 'SOLD':
            return 'danger';
        case 'RESERVED':
            return 'warning';
        case 'OUT_OF_STOCK':
            return 'secondary';
        case 'VERIFIED':
            return 'info';
        case 'PENDING_VERIFICATION':
            return 'warning';
        default:
            return 'secondary';
    }
}

// Add new product
async function addProduct() {
    // Reset form
    document.getElementById('productForm').reset();
    
    // Show modal
    const modal = new bootstrap.Modal(document.getElementById('addProductModal'));
    modal.show();
}

// Save product
async function saveProduct() {
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (!walletAddress) {
        Swal.fire({
            icon: 'error',
            title: 'Wallet Not Connected',
            text: 'Please connect your wallet to add a product',
            confirmButtonColor: '#dc3545'
        });
        return;
    }

    const formData = new FormData();
    formData.append('name', document.getElementById('productName').value);
    formData.append('description', document.getElementById('productDescription').value);
    formData.append('price', document.getElementById('productPrice').value);
    formData.append('quantity', document.getElementById('productQuantity').value);
    formData.append('category', document.getElementById('productCategory').value);
    formData.append('variety', document.getElementById('productVariety').value);
    formData.append('grade', document.getElementById('productGrade').value);
    formData.append('certification', document.getElementById('productCertification').value);
    formData.append('location', document.getElementById('productLocation').value);
    formData.append('image', document.getElementById('productImage').files[0]);
    formData.append('walletAddress', walletAddress);

    try {
        const response = await fetch('/api/products/create', {
            method: 'POST',
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            Swal.fire({
                icon: 'success',
                title: 'Product Added!',
                text: 'Your product has been added successfully',
                confirmButtonColor: '#28a745'
            });

            // Hide modal and reload products
            const modal = bootstrap.Modal.getInstance(document.getElementById('addProductModal'));
            modal.hide();
            
            loadFarmerProducts(walletAddress);
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: data.message || 'Failed to add product',
                confirmButtonColor: '#dc3545'
            });
        }
    } catch (error) {
        console.error('Error adding product:', error);
        Swal.fire({
            icon: 'error',
            title: 'Error',
            text: 'An error occurred while adding the product',
            confirmButtonColor: '#dc3545'
        });
    }
}

// Edit product
async function editProduct(productId) {
    // In a real implementation, you would fetch the product details and populate the form
    // For now, we'll show a message
    Swal.fire({
        icon: 'info',
        title: 'Edit Product',
        text: 'Edit functionality would be implemented here',
        confirmButtonColor: '#28a745'
    });
}

// Delete product
async function deleteProduct(productId) {
    const result = await Swal.fire({
        title: 'Are you sure?',
        text: "You won't be able to revert this!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#dc3545',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Yes, delete it!'
    });

    if (result.isConfirmed) {
        try {
            const response = await fetch(`/api/products/${productId}`, {
                method: 'DELETE'
            });

            const data = await response.json();

            if (data.success) {
                Swal.fire({
                    icon: 'success',
                    title: 'Deleted!',
                    text: 'Your product has been deleted.',
                    confirmButtonColor: '#28a745'
                });

                // Reload products
                const walletAddress = sessionStorage.getItem('walletAddress');
                if (walletAddress) {
                    loadFarmerProducts(walletAddress);
                }
            } else {
                Swal.fire({
                    icon: 'error',
                    title: 'Error',
                    text: data.message || 'Failed to delete product',
                    confirmButtonColor: '#dc3545'
                });
            }
        } catch (error) {
            console.error('Error deleting product:', error);
            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'An error occurred while deleting the product',
                confirmButtonColor: '#dc3545'
            });
        }
    }
}

// Initialize the page
document.addEventListener('DOMContentLoaded', function() {
    // Set up event listeners
    document.getElementById('connectWalletBtn').addEventListener('click', connectWallet);
    document.getElementById('addProductBtn').addEventListener('click', addProduct);
    document.getElementById('saveProductBtn').addEventListener('click', saveProduct);
    document.getElementById('viewProductsBtn').addEventListener('click', function() {
        // Scroll to products section
        document.getElementById('productsTable').scrollIntoView({ behavior: 'smooth' });
    });
    document.getElementById('viewSalesBtn').addEventListener('click', function() {
        // Show sales information
        Swal.fire({
            icon: 'info',
            title: 'Sales Information',
            text: 'Sales data would be displayed here in a full implementation',
            confirmButtonColor: '#28a745'
        });
    });

    // Product search
    document.getElementById('productSearch').addEventListener('input', function() {
        // In a real implementation, you would filter products
        // For now, we'll just show a message
    });

    // Check if wallet is already connected from previous session
    const walletAddress = sessionStorage.getItem('walletAddress');
    if (walletAddress) {
        document.getElementById('connectWalletBtn').innerHTML = 
            `<i class="fas fa-check-circle me-1"></i> Connected`;
        document.getElementById('connectWalletBtn').disabled = true;
        document.getElementById('walletAddressDisplay').textContent = walletAddress;
        
        // Load farmer data
        loadFarmerData(walletAddress);
    } else {
        // Show wallet connection prompt
        Swal.fire({
            icon: 'info',
            title: 'Connect Your Wallet',
            text: 'Please connect your wallet to access your dashboard',
            confirmButtonText: 'Connect Wallet',
            confirmButtonColor: '#28a745'
        }).then((result) => {
            if (result.isConfirmed) {
                connectWallet();
            }
        });
    }
});

// Utility function to truncate text
function truncateText(text, maxLength) {
    if (text.length <= maxLength) return text;
    return text.substr(0, maxLength) + '...';
}

// Utility function to format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}