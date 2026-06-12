import { request } from '@/utils/request';
import type { FileResponse } from './file';

export const uploadApi = {
  uploadFiles: async (projectId: string, files: File[]): Promise<FileResponse[]> => {
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });
    
    return request.post(`/projects/${projectId}/files/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};
