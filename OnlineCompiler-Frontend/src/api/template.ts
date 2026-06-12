import { request } from '@/utils/request';

export interface Template {
  id: string;
  name: string;
  language: string;
  icon: string;
  description: string;
}

export interface TemplateContentResponse {
  content: string;
}

export const templateApi = {
  getAllTemplates: async (): Promise<Template[]> => {
    return request.get('/templates');
  },

  getTemplatesByLanguage: async (language: string): Promise<Template[]> => {
    return request.get(`/templates/language/${language}`);
  },

  getTemplateContent: async (templateId: string, className?: string): Promise<TemplateContentResponse> => {
    const params = className ? { className } : {};
    return request.get(`/templates/${templateId}/content`, { params });
  },

  getSupportedLanguages: async (): Promise<string[]> => {
    return request.get('/templates/languages');
  },
};
