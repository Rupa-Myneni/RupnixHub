import API_URL from './api';
import { useState, useEffect, useCallback } from 'react';
import './App.css';

import Login from './pages/Login';
import Register from './pages/Register';
import AdminDashboard from './pages/AdminDashboard';

function App() {
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState([]);
  const [showCart, setShowCart] = useState(false);
  const [showAdmin, setShowAdmin] = useState(false);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cartMessage, setCartMessage] = useState('');

  const [authPage, setAuthPage] = useState('');

  const [currentUser, setCurrentUser] = useState(() => {
    try {
      const savedUser = localStorage.getItem('user');
      return savedUser ? JSON.parse(savedUser) : null;
    } catch {
      return null;
    }
  });

  const [placingOrder, setPlacingOrder] = useState(false);
  const [orderMessage, setOrderMessage] = useState('');

  const [showOrders, setShowOrders] = useState(false);
  const [orders, setOrders] = useState([]);
  const [ordersLoading, setOrdersLoading] = useState(false);
  const [ordersError, setOrdersError] = useState('');

  const isAdmin = currentUser?.role === 'ADMIN';

  // PRODUCT IMAGES

  const getProductImage = (name) => {
    const productName = name.toLowerCase();

    if (productName.includes('laptop')) {
      return 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=500';
    }

    if (productName.includes('keyboard')) {
      return 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500';
    }

    if (productName.includes('mouse')) {
      return 'https://images.unsplash.com/photo-1527814050087-3793815479db?w=500';
    }

    if (productName.includes('headphone')) {
      return 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500';
    }

    if (productName.includes('watch')) {
      return 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500';
    }

    if (productName.includes('speaker')) {
      return 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=500';
    }

    return 'https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=500';
  };

  // LOAD PRODUCTS WITH AUTOMATIC RETRY

  const loadProducts = useCallback(async () => {
    const maxAttempts = 3;
    const timeoutDuration = 45000;

    setLoading(true);
    setError('');

    for (let attempt = 1; attempt <= maxAttempts; attempt++) {
      const controller = new AbortController();

      const timeoutId = setTimeout(() => {
        controller.abort();
      }, timeoutDuration);

      try {
        console.log(`Loading products: attempt ${attempt}`);

        const response = await fetch(`${API_URL}/products`, {
          signal: controller.signal,
        });

        if (!response.ok) {
          throw new Error('Unable to fetch products');
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
          throw new Error('Invalid product response');
        }

        setProducts(data);
        setError('');
        setLoading(false);

        console.log('Products loaded successfully!');

        return;

      } catch (error) {
        console.error(
          `Product loading attempt ${attempt} failed:`,
          error
        );

        if (attempt === maxAttempts) {
          setError(
            'Our store is taking longer than expected to load. Please try again.'
          );

          setLoading(false);
          return;
        }

        await new Promise((resolve) => setTimeout(resolve, 5000));

      } finally {
        clearTimeout(timeoutId);
      }
    }
  }, []);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  // LOAD CART

  const loadCart = async () => {
    const token = localStorage.getItem('token');

    if (!token || isAdmin) {
      setCart([]);
      return;
    }

    try {
      const response = await fetch(`${API_URL}/cart`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        throw new Error('Could not load your cart');
      }

      const data = await response.json();

      const formattedCart = data.map((item) => ({
        ...item.product,
        cartItemId: item.id,
        quantity: item.quantity,
        subtotal: Number(item.subtotal),
      }));

      setCart(formattedCart);

    } catch (error) {
      console.error(error);
      setCartMessage(error.message);
    }
  };

  useEffect(() => {
    if (currentUser && !isAdmin) {
      loadCart();
    } else {
      setCart([]);
    }
  }, [currentUser]);

  // LOAD ORDERS

  const loadOrders = async () => {
    const token = localStorage.getItem('token');

    if (!token) {
      setOrdersError('Please login to view your orders.');
      return;
    }

    try {
      setOrdersLoading(true);
      setOrdersError('');

      const response = await fetch(`${API_URL}/orders`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        throw new Error('Could not load your order history.');
      }

      const data = await response.json();

      setOrders(data);

    } catch (error) {
      console.error(error);
      setOrdersError(error.message);

    } finally {
      setOrdersLoading(false);
    }
  };

  // OPEN ORDER HISTORY

  const openOrderHistory = async () => {
    setShowCart(false);
    setShowAdmin(false);
    setShowOrders(true);
    setOrderMessage('');

    await loadOrders();
  };

  // LOGIN

  const handleLogin = (userData) => {
    setCurrentUser(userData);
    setAuthPage('');
    setCartMessage('');
  };

  // REGISTER

  const handleRegister = () => {
    setAuthPage('login');
  };

  // LOGOUT

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    setCurrentUser(null);
    setCart([]);
    setOrders([]);
    setShowCart(false);
    setShowOrders(false);
    setShowAdmin(false);
    setAuthPage('');
    setCartMessage('');
    setOrderMessage('');
  };

  // ADD TO CART

  const addToCart = async (product) => {
    const token = localStorage.getItem('token');

    if (!token) {
      setAuthPage('login');
      setCartMessage('Please login before adding products to your cart.');
      return;
    }

    if (isAdmin) {
      setCartMessage('Admin accounts cannot use the customer cart.');
      return;
    }

    try {
      const response = await fetch(`${API_URL}/cart/add`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          productId: product.id,
          quantity: 1,
        }),
      });

      if (!response.ok) {
        const data = await response.json();

        throw new Error(
          data.message || 'Could not add product to cart'
        );
      }

      await loadCart();

      setCartMessage(`${product.name} added to your cart!`);
      setShowCart(true);
      setShowOrders(false);
      setShowAdmin(false);
      setOrderMessage('');

    } catch (error) {
      console.error(error);
      setCartMessage(error.message);
    }
  };

  // UPDATE CART

  const updateCartQuantity = async (cartItemId, quantity) => {
    const token = localStorage.getItem('token');

    if (quantity < 1) return;

    try {
      const response = await fetch(
        `${API_URL}/cart/update/${cartItemId}`,
        {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify({ quantity }),
        }
      );

      if (!response.ok) {
        const data = await response.json();

        throw new Error(
          data.message || 'Could not update quantity'
        );
      }

      await loadCart();

      setCartMessage('Cart updated successfully!');

    } catch (error) {
      console.error(error);
      setCartMessage(error.message);
    }
  };

  // REMOVE FROM CART

  const removeFromCart = async (cartItemId) => {
    const token = localStorage.getItem('token');

    try {
      const response = await fetch(
        `${API_URL}/cart/remove/${cartItemId}`,
        {
          method: 'DELETE',
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (!response.ok) {
        throw new Error('Could not remove item from cart');
      }

      await loadCart();

      setCartMessage('Item removed successfully!');

    } catch (error) {
      console.error(error);
      setCartMessage(error.message);
    }
  };

  // PLACE ORDER

  const placeOrder = async () => {
    const token = localStorage.getItem('token');

    if (!token) {
      setAuthPage('login');
      return;
    }

    if (cart.length === 0) {
      setOrderMessage('Your cart is empty.');
      return;
    }

    try {
      setPlacingOrder(true);
      setOrderMessage('');
      setCartMessage('');

      const response = await fetch(`${API_URL}/orders/place`, {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        let errorMessage = 'Could not place your order.';

        try {
          const data = await response.json();

          errorMessage = data.message || errorMessage;

        } catch {
          // Keep default error message.
        }

        throw new Error(errorMessage);
      }

      await loadCart();

      setOrderMessage(
        '🎉 Your order has been placed successfully!'
      );

      await loadOrders();

    } catch (error) {
      console.error(error);
      setOrderMessage(error.message);

    } finally {
      setPlacingOrder(false);
    }
  };

  // CART CALCULATIONS

  const cartCount = cart.reduce(
    (total, item) => total + item.quantity,
    0
  );

  const cartTotal = cart.reduce(
    (total, item) => total + item.subtotal,
    0
  );

  return (
    <div className="app">

      {/* NAVBAR */}

      <header className="navbar">

        <h1 className="logo">RupnixHub.</h1>

        <nav>
          <a href="#home" onClick={() => setShowAdmin(false)}>
            Home
          </a>

          <a href="#products" onClick={() => setShowAdmin(false)}>
            Products
          </a>

          <a href="#about">
            About
          </a>
        </nav>

        <div className="navbar-actions">

          {currentUser ? (
            <>
              <span>Welcome, {currentUser.name}!</span>

              {isAdmin ? (
                <button
                  className="cart-button"
                  onClick={() => {
                    setShowAdmin(true);
                    setShowCart(false);
                    setShowOrders(false);
                  }}
                >
                  Admin Dashboard
                </button>
              ) : (
                <button
                  className="cart-button"
                  onClick={openOrderHistory}
                >
                  My Orders
                </button>
              )}

              <button
                className="cart-button"
                onClick={handleLogout}
              >
                Logout
              </button>
            </>
          ) : (
            <>
              <button
                className="cart-button"
                onClick={() => setAuthPage('login')}
              >
                Login
              </button>

              <button
                className="cart-button"
                onClick={() => setAuthPage('register')}
              >
                Register
              </button>
            </>
          )}

          {!isAdmin && (
            <button
              className="cart-button"
              onClick={() => {
                setShowCart(!showCart);
                setShowOrders(false);
                setShowAdmin(false);
                setCartMessage('');
                setOrderMessage('');
              }}
            >
              🛒 Cart ({cartCount})
            </button>
          )}

        </div>

      </header>

      {/* LOGIN */}

      {authPage === 'login' && (
        <Login
          onLogin={handleLogin}
          onSwitchToRegister={() => setAuthPage('register')}
        />
      )}

      {/* REGISTER */}

      {authPage === 'register' && (
        <Register
          onRegister={handleRegister}
          onSwitchToLogin={() => setAuthPage('login')}
        />
      )}

      {/* ADMIN DASHBOARD */}

      {showAdmin && isAdmin && authPage === '' && (
        <AdminDashboard
          onProductsChanged={loadProducts}
        />
      )}

      {/* SHOPPING CART */}

      {showCart && !isAdmin && (
        <section className="cart-section">

          <h2>Your Shopping Cart</h2>

          {cartMessage && <p>{cartMessage}</p>}

          {orderMessage && <p>{orderMessage}</p>}

          {!currentUser ? (
            <p>Please login to view your cart.</p>
          ) : cart.length === 0 ? (
            <p>Your cart is empty.</p>
          ) : (
            <>
              {cart.map((item) => (
                <div className="cart-item" key={item.cartItemId}>

                  <div className="cart-product-image">
                    <img
                      src={getProductImage(item.name)}
                      alt={item.name}
                    />
                  </div>

                  <div className="cart-item-details">

                    <h3>{item.name}</h3>

                    <p>
                      Price: ₹
                      {Number(item.price).toLocaleString('en-IN')}
                    </p>

                    <p>Quantity: {item.quantity}</p>

                    <p>
                      Subtotal: ₹
                      {item.subtotal.toLocaleString('en-IN')}
                    </p>

                    <button
                      className="cart-button"
                      onClick={() =>
                        updateCartQuantity(
                          item.cartItemId,
                          item.quantity - 1
                        )
                      }
                      disabled={item.quantity <= 1}
                    >
                      -
                    </button>

                    <button
                      className="cart-button"
                      onClick={() =>
                        updateCartQuantity(
                          item.cartItemId,
                          item.quantity + 1
                        )
                      }
                    >
                      +
                    </button>

                  </div>

                  <button
                    className="remove-button"
                    onClick={() => removeFromCart(item.cartItemId)}
                  >
                    Remove
                  </button>

                </div>
              ))}

              <h3>
                Total: ₹{cartTotal.toLocaleString('en-IN')}
              </h3>

              <button
                className="add-button"
                onClick={placeOrder}
                disabled={placingOrder || cart.length === 0}
              >
                {placingOrder ? 'Placing Order...' : 'Place Order'}
              </button>

            </>
          )}

        </section>
      )}

      {/* ORDER HISTORY */}

      {showOrders && !isAdmin && (
        <section className="order-history">

          <h2>My Orders</h2>

          {ordersLoading && <p>Loading your orders...</p>}

          {ordersError && <p>{ordersError}</p>}

          {!ordersLoading &&
            !ordersError &&
            orders.length === 0 && (
              <p>You haven't placed any orders yet.</p>
            )}

          {!ordersLoading &&
            !ordersError &&
            orders.map((order) => (
              <div className="order-card" key={order.id}>

                <h3>Order #{order.id}</h3>

                <p>
                  <strong>Order Date:</strong>{' '}
                  {new Date(order.orderDate).toLocaleString('en-IN')}
                </p>

                <p>
                  <strong>Status:</strong> {order.status}
                </p>

                <h4>Ordered Products</h4>

                {order.items?.map((item) => (
                  <div className="order-item" key={item.id}>

                    <p>
                      <strong>{item.product.name}</strong>
                    </p>

                    <p>Quantity: {item.quantity}</p>

                    <p>
                      Price: ₹
                      {Number(item.price).toLocaleString('en-IN')}
                    </p>

                    <p>
                      Subtotal: ₹
                      {Number(item.subtotal).toLocaleString('en-IN')}
                    </p>

                  </div>
                ))}

                <h3>
                  Total: ₹
                  {Number(order.totalAmount).toLocaleString('en-IN')}
                </h3>

              </div>
            ))}

          <button
            className="cart-button"
            onClick={loadOrders}
            disabled={ordersLoading}
          >
            Refresh Orders
          </button>

        </section>
      )}

      {/* HOMEPAGE */}

      {authPage === '' && !showAdmin && (

        <main>

          <section className="hero" id="home">

            <div>

              <p className="tagline">
                WELCOME TO RUPNIXHUB
              </p>

              <h2>Discover Products You'll Love.</h2>

              <p>
                Explore quality products at amazing prices.
                Your next favourite purchase is just a click away.
              </p>

              <a href="#products" className="shop-button">
                Shop Now
              </a>

            </div>

          </section>

          {/* PRODUCTS */}

          <section className="products-section" id="products">

            <h2>Featured Products</h2>

            <p className="section-description">
              Explore our popular collection.
            </p>

            {loading && (
              <div className="loading-container">

                <div className="loading-spinner"></div>

                <h3>Waking up RupnixHub...</h3>

                <p>
                  We're getting our store ready.
                  Please wait while we load the latest products for you.
                </p>

              </div>
            )}

            {error && (
              <div className="error-container">

                <p>{error}</p>

                <button
                  className="add-button"
                  onClick={loadProducts}
                  disabled={loading}
                >
                  Try Again
                </button>

              </div>
            )}

            {!loading && !error && products.length === 0 && (
              <p>No products available.</p>
            )}

            {!loading && !error && (

              <div className="product-grid">

                {products.map((product) => (
                  <div className="product-card" key={product.id}>

                    <div className="product-image">

                      <img
                        src={getProductImage(product.name)}
                        alt={product.name}
                        onError={(event) => {
                          event.currentTarget.style.display = 'none';
                        }}
                      />

                    </div>

                    <h3>{product.name}</h3>

                    <p>{product.description}</p>

                    <h4>
                      ₹
                      {Number(product.price).toLocaleString('en-IN')}
                    </h4>

                    <p>
                      {product.quantity > 0
                        ? `In stock: ${product.quantity}`
                        : 'Out of stock'}
                    </p>

                    <button
                      className="add-button"
                      onClick={() => addToCart(product)}
                      disabled={product.quantity <= 0}
                    >
                      {product.quantity <= 0
                        ? 'Out of Stock'
                        : 'Add to Cart'}
                    </button>

                  </div>
                ))}

              </div>

            )}

          </section>

        </main>

      )}

      {/* FOOTER */}

      <footer id="about">
        <p>© 2026 RupnixHub. All rights reserved.</p>
      </footer>

    </div>
  );
}

export default App;