import axios from 'axios';

// In production set VITE_API_URL to your backend (e.g. https://your-app.onrender.com)
const API_BASE = import.meta.env.VITE_API_URL || '';

const client = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

export const getItems = (activeOnly = false) =>
  client.get(`/api/items${activeOnly ? '?activeOnly=true' : ''}`).then(r => r.data);

export const createItem = (data) =>
  client.post('/api/items', data).then(r => r.data);

export const updateItem = (id, data) =>
  client.put(`/api/items/${id}`, data).then(r => r.data);

export const deleteItem = (id) =>
  client.delete(`/api/items/${id}`);

export const processCommand = (text, language = 'en') =>
  client.post('/api/commands', { text, language }).then(r => r.data);

export const searchProducts = (params) =>
  client.get('/api/products/search', { params }).then(r => r.data);

export const getSuggestions = () =>
  client.get('/api/suggestions').then(r => r.data);

export const getSeasonal = () =>
  client.get('/api/seasonal').then(r => r.data);

export const getSubstitutes = (product) =>
  client.get(`/api/substitutes/${encodeURIComponent(product)}`).then(r => r.data);

export default client;