import { request } from '@/utils/request';
import type { CompileRequest } from '@/types/api';
import type { CompileResult } from '@/types/model';

export const compileApi = {
  compile: async (data: CompileRequest): Promise<CompileResult> => {
    return request.post('/compile', data);
  },

  getResult: async (id: string): Promise<CompileResult> => {
    return request.get(`/compile/${id}`);
  },
};