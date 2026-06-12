import { request } from '@/utils/request';

export interface VersionInfo {
  id: number;
  fileId: number;
  versionNumber: number;
  content: string;
  description: string;
  modifiedBy: string;
  isMajor: boolean;
  createdAt: string;
}

export const versionApi = {
  createVersion: async (fileId: string, description?: string, isMajor: boolean = false): Promise<VersionInfo> => {
    const params: Record<string, string | boolean> = { isMajor };
    if (description) {
      params.description = description;
    }
    return request.post(`/versions/files/${fileId}`, null, { params });
  },

  getFileVersions: async (fileId: string): Promise<VersionInfo[]> => {
    return request.get(`/versions/files/${fileId}`);
  },

  getVersion: async (fileId: string, versionNumber: number): Promise<VersionInfo> => {
    return request.get(`/versions/files/${fileId}/${versionNumber}`);
  },

  restoreVersion: async (fileId: string, versionNumber: number): Promise<VersionInfo> => {
    return request.put(`/versions/files/${fileId}/${versionNumber}/restore`);
  },

  deleteVersion: async (fileId: string, versionNumber: number): Promise<void> => {
    return request.delete(`/versions/files/${fileId}/${versionNumber}`);
  },

  getVersionCount: async (fileId: string): Promise<number> => {
    return request.get(`/versions/files/${fileId}/count`);
  },
};
