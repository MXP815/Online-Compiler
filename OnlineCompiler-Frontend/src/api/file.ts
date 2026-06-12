import { request } from '@/utils/request';
import type { CreateFileRequest, UpdateFileRequest } from '@/types/api';
import type { File } from '@/types/model';

export type FileResponse = File;

export const fileApi = {
  getAllByProject: async (projectId: string): Promise<File[]> => {
    return request.get(`/projects/${projectId}/files`);
  },

  getById: async (id: string): Promise<File> => {
    return request.get(`/files/${id}`);
  },

  create: async (projectId: string, data: CreateFileRequest): Promise<File> => {
    return request.post(`/projects/${projectId}/files`, data);
  },

  update: async (id: string, data: UpdateFileRequest): Promise<File> => {
    return request.put(`/files/${id}`, data);
  },

  delete: async (id: string): Promise<void> => {
    return request.delete(`/files/${id}`);
  },
};