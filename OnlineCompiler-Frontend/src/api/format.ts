import { request } from '@/utils/request';

export interface FormatResponse {
  formattedCode: string;
}

export const formatApi = {
  formatCode: async (code: string, language: string = 'JAVA'): Promise<FormatResponse> => {
    return request.post('/format', null, {
      params: { code, language },
    });
  },

  formatJava: async (code: string): Promise<FormatResponse> => {
    return request.post('/format/java', null, { params: { code } });
  },

  formatPython: async (code: string): Promise<FormatResponse> => {
    return request.post('/format/python', null, { params: { code } });
  },

  formatJavaScript: async (code: string): Promise<FormatResponse> => {
    return request.post('/format/javascript', null, { params: { code } });
  },

  formatTypeScript: async (code: string): Promise<FormatResponse> => {
    return request.post('/format/typescript', null, { params: { code } });
  },
};
