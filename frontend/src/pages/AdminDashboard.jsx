import API_URL from '../api';
import { useEffect, useState } from 'react';

function AdminDashboard({ onProductsChanged }) {
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);

  const [loading, setLoading] = useState(true);
  const [ordersLoading, setOrdersLoading] = useState(true);

  const [message, setMessage] = useState('');
  const [ordersError, setOrdersError] = useState('');

  const [editingId, setEditingId] = useState(null);

  const [form, setForm] = useState({
    name: '',
    description: '',
    price: '',
    quantity: ''
  });

  const token = localStorage.getItem('token');

  // LOAD PRODUCTS
  const loadProducts = async () => {
    try {
      setLoading(true);

      const response = await fetch(`${API_URL}/products`, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      if (!response.ok) {
        throw new Error('Failed to load products');
      }

      const data = await response.json();
      setProducts(data);

    } catch (error) {
      console.error(error);
      setMessage(error.message);
    } finally {
      setLoading(false);
    }
  };

  // LOAD ALL CUSTOMER ORDERS
  const loadOrders = async () => {
    try {
      setOrdersLoading(true);
      setOrdersError('');

      const response = await fetch(
        `${API_URL}/orders/admin/all`,
        {
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      );

      if (!response.ok) {
        throw new Error('Failed to load customer orders');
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

  // LOAD DATA WHEN DASHBOARD OPENS
  useEffect(() => {
    loadProducts();
    loadOrders();
  }, []);

  // REFRESH CUSTOMER CATALOGUE
  const refreshAllProducts = async () => {
    await loadProducts();

    if (onProductsChanged) {
      await onProductsChanged();
    }
  };

  // FORM INPUTS
  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  // RESET FORM
  const resetForm = () => {
    setForm({
      name: '',
      description: '',
      price: '',
      quantity: ''
    });

    setEditingId(null);
  };

  // ADD OR UPDATE PRODUCT
  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage('');

    const productData = {
      name: form.name,
      description: form.description,
      price: Number(form.price),
      quantity: Number(form.quantity)
    };

    try {
      const url = editingId
        ? `${API_URL}/products/${editingId}`
        : `${API_URL}/products`;

      const response = await fetch(url, {
        method: editingId ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify(productData)
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Unable to save product');
      }

      setMessage(
        editingId
          ? 'Product updated successfully!'
          : 'Product added successfully!'
      );

      resetForm();

      await refreshAllProducts();

    } catch (error) {
      setMessage(error.message);
    }
  };

  // EDIT PRODUCT
  const handleEdit = (product) => {
    setEditingId(product.id);

    setForm({
      name: product.name,
      description: product.description,
      price: product.price,
      quantity: product.quantity
    });

    setMessage('');

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  };

  // DELETE PRODUCT
  const handleDelete = async (product) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${product.name}"?`
    );

    if (!confirmed) {
      return;
    }

    setMessage('');

    try {
      const response = await fetch(
        `${API_URL}/products/${product.id}`,
        {
          method: 'DELETE',
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      );

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Unable to delete product');
      }

      if (editingId === product.id) {
        resetForm();
      }

      setMessage('Product deleted successfully!');

      await refreshAllProducts();

    } catch (error) {
      setMessage(error.message);
    }
  };

  // FORMAT DATE
  const formatDate = (date) => {
    if (!date) {
      return 'Not available';
    }

    return new Date(date).toLocaleString('en-IN');
  };

  return (
    <div className="admin-dashboard">

      <h1>Admin Dashboard</h1>

      <p>Manage your RupnixHub products and customer orders here.</p>

      {/* PRODUCT FORM */}
      <div className="admin-form">

        <h2>
          {editingId ? 'Edit Product' : 'Add New Product'}
        </h2>

        <form onSubmit={handleSubmit}>

          <input
            type="text"
            name="name"
            placeholder="Product Name"
            value={form.name}
            onChange={handleChange}
            required
          />

          <textarea
            name="description"
            placeholder="Product Description"
            value={form.description}
            onChange={handleChange}
            required
          />

          <input
            type="number"
            name="price"
            placeholder="Price"
            value={form.price}
            onChange={handleChange}
            min="0.01"
            step="0.01"
            required
          />

          <input
            type="number"
            name="quantity"
            placeholder="Stock Quantity"
            value={form.quantity}
            onChange={handleChange}
            min="0"
            required
          />

          <button type="submit">
            {editingId ? 'Update Product' : 'Add Product'}
          </button>

          {editingId && (
            <button
              type="button"
              onClick={resetForm}
            >
              Cancel Edit
            </button>
          )}

        </form>

        {message && <p>{message}</p>}

      </div>

      {/* PRODUCT INVENTORY */}
      <div className="admin-product-list">

        <h2>Product Inventory</h2>

        <p>Total Products: {products.length}</p>

        {loading ? (
          <p>Loading products...</p>
        ) : products.length === 0 ? (
          <p>No products available.</p>
        ) : (
          products.map((product) => (

            <div
              className="admin-product-card"
              key={product.id}
            >

              <h3>{product.name}</h3>

              <p>ID: {product.id}</p>

              <p>{product.description}</p>

              <p>
                Price: ₹{Number(product.price).toLocaleString('en-IN')}
              </p>

              <p>Stock: {product.quantity}</p>

              <button
                type="button"
                onClick={() => handleEdit(product)}
              >
                Edit Product
              </button>

              <button
                type="button"
                onClick={() => handleDelete(product)}
              >
                Delete Product
              </button>

            </div>
          ))
        )}

        <button
          type="button"
          onClick={refreshAllProducts}
        >
          Refresh Inventory
        </button>

      </div>

      {/* CUSTOMER ORDERS */}
      <div className="admin-orders">

        <h2>Customer Orders</h2>

        <p>Total Orders: {orders.length}</p>

        <button
          type="button"
          onClick={loadOrders}
          disabled={ordersLoading}
        >
          {ordersLoading ? 'Loading...' : 'Refresh Orders'}
        </button>

        {ordersError && (
          <p>{ordersError}</p>
        )}

        {ordersLoading ? (
          <p>Loading customer orders...</p>
        ) : orders.length === 0 ? (
          <p>No customer orders available.</p>
        ) : (
          orders.map((order) => (

            <div
              className="admin-order-card"
              key={order.id}
            >

              <h3>Order #{order.id}</h3>

              <p>
                Customer: {order.user?.name || 'Unknown'}
              </p>

              <p>
                Email: {order.user?.email || 'Not available'}
              </p>

              <p>
                Order Date: {formatDate(order.orderDate)}
              </p>

              <p>
                Status: {order.status || 'Not available'}
              </p>

              <h4>Ordered Products</h4>

              {order.items?.length > 0 ? (
                order.items.map((item) => (

                  <div key={item.id}>

                    <p>
                      Product: {item.product?.name || 'Unknown Product'}
                    </p>

                    <p>
                      Quantity: {item.quantity}
                    </p>

                    <p>
                      Price: ₹{Number(item.price).toLocaleString('en-IN')}
                    </p>

                    <p>
                      Subtotal: ₹{Number(item.subtotal).toLocaleString('en-IN')}
                    </p>

                    <hr />

                  </div>

                ))
              ) : (
                <p>No product details available.</p>
              )}

              <h3>
                Grand Total: ₹{Number(order.totalAmount ?? 0).toLocaleString('en-IN')}
              </h3>

            </div>

          ))
        )}

      </div>

    </div>
  );
}

export default AdminDashboard;