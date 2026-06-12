import axios from 'axios';
import { storage } from './storage';

const API_BASE = import.meta.env.VITE_API_BASE || '/api';

function isValidJwt(token: string): boolean {
  if (!token) return false;
  const parts = token.split('.');
  return parts.length === 3 && parts.every(part => part.length > 0);
}

const request = axios.create({
  baseURL: API_BASE,
  timeout: 90000, // 90秒超时
});

request.interceptors.request.use(
  (config) => {
    const token = storage.getToken();
    console.log('Request URL:', config.url);
    console.log('Token found:', !!token);
    if (token && isValidJwt(token)) {
      config.headers.Authorization = `Bearer ${token}`;
      console.log('Authorization header set');
    } else if (!token) {
      console.log('No token found in storage');
    } else {
      console.log('Invalid JWT token format');
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

request.interceptors.response.use(
  (response) => {
    // 如果响应是 ApiResponse 格式，提取 data 字段
    if (response.data && response.data.data !== undefined) {
      return response.data.data;
    }
    return response.data;
  },
  (error) => {
    if (error.response?.status === 401) {
      storage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export { request, API_BASE };