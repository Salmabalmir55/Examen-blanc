import axios from 'axios';
import keycloak from './keycloak';

// Toutes les requêtes passent par la Gateway, avec le jeton JWT Keycloak
const api = axios.create({ baseURL: import.meta.env.VITE_GATEWAY_URL || 'http://localhost:9999' });

api.interceptors.request.use(async (config) => {
  await keycloak.updateToken(30).catch(() => keycloak.login());
  config.headers.Authorization = `Bearer ${keycloak.token}`;
  return config;
});

export const errorMessage = (error) =>
  error?.response?.data?.detail || error?.response?.data?.message || error.message;

export const customersApi = {
  list: () => api.get('/customer-service/queries/customers').then((r) => r.data),
  create: (c) => api.post('/customer-service/commands/customers', c).then((r) => r.data),
  update: (id, c) => api.put(`/customer-service/commands/customers/${id}`, c),
  events: (id) => api.get(`/customer-service/commands/customers/${id}/events`).then((r) => r.data),
};

export const inventoryApi = {
  categories: () => api.get('/inventory-service/queries/categories').then((r) => r.data),
  createCategory: (c) => api.post('/inventory-service/commands/categories', c).then((r) => r.data),
  products: () => api.get('/inventory-service/queries/products').then((r) => r.data),
  createProduct: (p) => api.post('/inventory-service/commands/products', p).then((r) => r.data),
  addStock: (id, quantity) => api.post(`/inventory-service/commands/products/${id}/stock`, { quantity }),
  changeState: (id, state) => api.put(`/inventory-service/commands/products/${id}/state`, { state }),
  events: (id) => api.get(`/inventory-service/commands/products/${id}/events`).then((r) => r.data),
};

export const ordersApi = {
  list: () => api.get('/order-service/queries/orders').then((r) => r.data),
  create: (o) => api.post('/order-service/commands/orders', o).then((r) => r.data),
  changeStatus: (id, status, reason) =>
    api.put(`/order-service/commands/orders/${id}/status`, { status, reason }),
  events: (id) => api.get(`/order-service/commands/orders/${id}/events`).then((r) => r.data),
};

export const analyticsApi = {
  stats: (seconds = 60) =>
    api.get('/analytics-service/analytics/stats', { params: { seconds } }).then((r) => r.data),
};
