import axios from 'axios';
import { API_CONFIG } from '../config';

const apiClient = axios.create({
  baseURL: API_CONFIG.BASE,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const authString = btoa(`${API_CONFIG.USERNAME}:${API_CONFIG.PASSWORD}`);
  config.headers.Authorization = `Basic ${authString}`;
  return config;
});

export default apiClient;
