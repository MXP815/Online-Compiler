import { request } from '@/utils/request';
import type { LoginRequest, RegisterRequest, AuthResponse, ApiResponse } from '@/types/api';
import type { User } from '@/types/model';

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    return request.post('/auth/login', data);
  },

  register: async (data: RegisterRequest): Promise<AuthResponse> => {
    return request.post('/auth/register', data);
  },

  getCurrentUser: async (): Promise<User> => {
    return request.get('/auth/me');
  },
};