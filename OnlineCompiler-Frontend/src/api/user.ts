import { request } from '@/utils/request';
import type { UserResponse, UpdateUserRequest, ChangePasswordRequest } from '@/types/api';

export const userApi = {
  getCurrentUser: async (): Promise<UserResponse> => {
    return request.get('/users/me');
  },

  updateUser: async (data: UpdateUserRequest): Promise<UserResponse> => {
    return request.put('/users/me', data);
  },

  uploadAvatar: async (file: File): Promise<UserResponse> => {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/users/me/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  changePassword: async (data: ChangePasswordRequest): Promise<void> => {
    return request.post('/users/me/change-password', data);
  },
};
