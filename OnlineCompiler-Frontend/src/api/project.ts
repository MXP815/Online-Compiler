import { request } from '@/utils/request';
import type { CreateProjectRequest, UpdateProjectRequest } from '@/types/api';
import type { Project } from '@/types/model';

export const projectApi = {
  getAll: async (): Promise<Project[]> => {
    return request.get('/projects');
  },

  getById: async (id: string): Promise<Project> => {
    return request.get(`/projects/${id}`);
  },

  create: async (data: CreateProjectRequest): Promise<Project> => {
    return request.post('/projects', data);
  },

  update: async (id: string, data: UpdateProjectRequest): Promise<Project> => {
    return request.put(`/projects/${id}`, data);
  },

  delete: async (id: string): Promise<void> => {
    return request.delete(`/projects/${id}`);
  },
};