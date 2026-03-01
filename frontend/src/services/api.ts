import axios from 'axios';
import {
  Order,
  Product,
  User,
  Payment,
  CreateOrderRequest,
  CreateProductRequest,
  CreateUserRequest,
  ProcessPaymentRequest,
  OrderStatusHistory,
} from '../types';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
  withCredentials: true,
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => config,
  (error) => Promise.reject(error)
);

// Response interceptor
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response?.status === 401 &&
      !error.config?.url?.includes('/auth/me') &&
      !error.config?.url?.includes('/auth/login') &&
      window.location.pathname !== '/login'
    ) {
      window.location.href = '/login';
    }
    const message =
      error.response?.data?.message || error.message || 'An error occurred';
    return Promise.reject(new Error(message));
  }
);

// ─── Orders ───────────────────────────────────────────────────────────────────

export const getAllOrders = async (): Promise<Order[]> => {
  const response = await apiClient.get<Order[]>('/api/orders');
  return response.data;
};

export const getOrderById = async (id: number): Promise<Order> => {
  const response = await apiClient.get<Order>(`/api/orders/${id}`);
  return response.data;
};

export const getOrdersByUser = async (userId: number): Promise<Order[]> => {
  const response = await apiClient.get<Order[]>(`/api/orders/user/${userId}`);
  return response.data;
};

export const createOrder = async (data: CreateOrderRequest): Promise<Order> => {
  const response = await apiClient.post<Order>('/api/orders', data);
  return response.data;
};

export const updateOrderStatus = async (
  id: number,
  action: string
): Promise<Order> => {
  const response = await apiClient.put<Order>(`/api/orders/${id}/status`, {
    action,
  });
  return response.data;
};

export const cancelOrder = async (id: number): Promise<void> => {
  await apiClient.delete(`/api/orders/${id}`);
};

// ─── Products ─────────────────────────────────────────────────────────────────

export const getAllProducts = async (): Promise<Product[]> => {
  const response = await apiClient.get<Product[]>('/api/products');
  return response.data;
};

export const getProductById = async (id: number): Promise<Product> => {
  const response = await apiClient.get<Product>(`/api/products/${id}`);
  return response.data;
};

export const createProduct = async (
  data: CreateProductRequest
): Promise<Product> => {
  const response = await apiClient.post<Product>('/api/products', data);
  return response.data;
};

export const updateProduct = async (
  id: number,
  data: Partial<CreateProductRequest>
): Promise<Product> => {
  const response = await apiClient.put<Product>(`/api/products/${id}`, data);
  return response.data;
};

export const deleteProduct = async (id: number): Promise<void> => {
  await apiClient.delete(`/api/products/${id}`);
};

// ─── Users ────────────────────────────────────────────────────────────────────

export const getAllUsers = async (): Promise<User[]> => {
  const response = await apiClient.get<User[]>('/api/users');
  return response.data;
};

export const getUserById = async (id: number): Promise<User> => {
  const response = await apiClient.get<User>(`/api/users/${id}`);
  return response.data;
};

export const createUser = async (data: CreateUserRequest): Promise<User> => {
  const response = await apiClient.post<User>('/api/users', data);
  return response.data;
};

export const updateUser = async (
  id: number,
  data: Partial<CreateUserRequest>
): Promise<User> => {
  const response = await apiClient.put<User>(`/api/users/${id}`, data);
  return response.data;
};

// ─── Payments ─────────────────────────────────────────────────────────────────

export const getPaymentsByOrder = async (
  orderId: number
): Promise<Payment[]> => {
  const response = await apiClient.get<Payment[]>(
    `/api/payments/order/${orderId}`
  );
  return response.data;
};

export const processPayment = async (
  data: ProcessPaymentRequest
): Promise<Payment> => {
  const response = await apiClient.post<Payment>('/api/payments', data);
  return response.data;
};

export const getOrderStatusHistory = (orderId: number): Promise<OrderStatusHistory[]> =>
  apiClient.get(`/api/orders/${orderId}/history`).then(r => r.data);

export const uploadProductImage = (file: File): Promise<{ url: string }> => {
  const formData = new FormData();
  formData.append('file', file);
  return apiClient.post('/api/images/upload', formData, {
    headers: { 'Content-Type': undefined },
  }).then(r => r.data);
};

// ─── Auth ─────────────────────────────────────────────────────────────────────

export const login = (email: string, password: string): Promise<User> =>
  apiClient.post('/api/auth/login', { email, password }).then(r => r.data);

export const logout = (): Promise<void> =>
  apiClient.post('/api/auth/logout').then(() => undefined);

export const getMe = (): Promise<User> =>
  apiClient.get('/api/auth/me').then(r => r.data);

export const register = (data: {
  name: string; email: string; password: string; phone?: string; address?: string;
}): Promise<User> =>
  apiClient.post('/api/auth/register', data).then(r => r.data);

export default apiClient;
