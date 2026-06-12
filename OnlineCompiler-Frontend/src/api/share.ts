import { request } from '@/utils/request';

export interface ShareInfo {
  id: number;
  shareUrl: string;
  shareToken: string;
  projectId: number;
  projectName: string;
  permission: string;
  expireTime: string | null;
  enabled: boolean;
  visitCount: number;
  sharedBy: string;
  createdAt: string;
}

export const shareApi = {
  createShare: async (projectId: string, permission: string = 'READ_ONLY', expireHours?: number): Promise<ShareInfo> => {
    const params: Record<string, string | number> = { permission };
    if (expireHours !== undefined) {
      params.expireHours = expireHours;
    }
    return request.post(`/shares/projects/${projectId}`, null, { params });
  },

  getProjectShares: async (projectId: string): Promise<ShareInfo[]> => {
    return request.get(`/shares/projects/${projectId}`);
  },

  getShareByToken: async (shareToken: string): Promise<ShareInfo> => {
    return request.get(`/shares/${shareToken}`);
  },

  disableShare: async (shareId: number): Promise<void> => {
    return request.put(`/shares/${shareId}/disable`);
  },

  deleteShare: async (shareId: number): Promise<void> => {
    return request.delete(`/shares/${shareId}`);
  },

  disableAllShares: async (projectId: string): Promise<void> => {
    return request.put(`/shares/projects/${projectId}/disable-all`);
  },
};
