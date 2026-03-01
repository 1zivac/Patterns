import React, { useEffect } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';
import Dashboard from './pages/Dashboard';
import OrderList from './pages/Orders/OrderList';
import OrderDetail from './pages/Orders/OrderDetail';
import CreateOrder from './pages/Orders/CreateOrder';
import Products from './pages/Products';
import Customers from './pages/Customers';
import Login from './pages/Login';
import Register from './pages/Register';
import { getMe } from './services/api';
import { setUser } from './store/authSlice';

const App: React.FC = () => {
  const dispatch = useDispatch();

  useEffect(() => {
    getMe().then(user => dispatch(setUser(user))).catch(() => {});
  }, []);

  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route
        path="/*"
        element={
          <ProtectedRoute>
            <Layout>
              <Routes>
                <Route path="/" element={<Navigate to="/dashboard" replace />} />
                <Route
                  path="/dashboard"
                  element={
                    <ProtectedRoute requireRole="ADMIN">
                      <Dashboard />
                    </ProtectedRoute>
                  }
                />
                <Route path="/orders" element={<OrderList />} />
                <Route path="/orders/new" element={<CreateOrder />} />
                <Route path="/orders/:id" element={<OrderDetail />} />
                <Route path="/products" element={<Products />} />
                <Route
                  path="/customers"
                  element={
                    <ProtectedRoute requireRole="ADMIN">
                      <Customers />
                    </ProtectedRoute>
                  }
                />
              </Routes>
            </Layout>
          </ProtectedRoute>
        }
      />
    </Routes>
  );
};

export default App;
