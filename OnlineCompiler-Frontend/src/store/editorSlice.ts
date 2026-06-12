import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { fileApi } from '@/api/file';
import type { CreateFileRequest, UpdateFileRequest } from '@/types/api';
import type { File } from '@/types/model';

interface EditorState {
  files: File[];
  currentFile: File | null;
  activeTabId: string | null;
  isLoading: boolean;
  error: string | null;
}

const initialState: EditorState = {
  files: [],
  currentFile: null,
  activeTabId: null,
  isLoading: false,
  error: null,
};

export const fetchFiles = createAsyncThunk('editor/fetchFiles', async (projectId: string) => {
  return fileApi.getAllByProject(projectId);
});

export const fetchFileContent = createAsyncThunk('editor/fetchFileContent', async (fileId: string) => {
  return fileApi.getById(fileId);
});

export const createFile = createAsyncThunk('editor/createFile', async ({ projectId, data }: { projectId: string; data: CreateFileRequest }) => {
  return fileApi.create(projectId, data);
});

export const updateFile = createAsyncThunk('editor/updateFile', async ({ fileId, content, name, path }: { fileId: string; content?: string; name?: string; path?: string }) => {
  const updateData: UpdateFileRequest = {};
  if (content !== undefined) updateData.content = content;
  if (name !== undefined) updateData.name = name;
  if (path !== undefined) updateData.path = path;
  return fileApi.update(fileId, updateData);
});

export const deleteFile = createAsyncThunk('editor/deleteFile', async (fileId: string) => {
  await fileApi.delete(fileId);
  return fileId;
});

const editorSlice = createSlice({
  name: 'editor',
  initialState,
  reducers: {
    setActiveTab: (state, action) => {
      state.activeTabId = action.payload;
      state.currentFile = state.files.find((f) => f.id === action.payload) || null;
    },
    updateFileContent: (state, action) => {
      const { fileId, content } = action.payload;
      const file = state.files.find((f) => f.id === fileId);
      if (file) {
        file.content = content;
      }
      if (state.currentFile && state.currentFile.id === fileId) {
        state.currentFile.content = content;
      }
    },
    clearEditor: (state) => {
      state.files = [];
      state.currentFile = null;
      state.activeTabId = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchFiles.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchFiles.fulfilled, (state, action) => {
        state.isLoading = false;
        state.files = action.payload || [];
        const files = action.payload || [];
        if (files.length > 0 && !state.activeTabId) {
          state.activeTabId = files[0].id;
          state.currentFile = files[0];
        }
      })
      .addCase(fetchFiles.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message || '获取文件列表失败';
      })
      .addCase(fetchFileContent.fulfilled, (state, action) => {
        const payload = action.payload;
        const index = state.files.findIndex((f) => f.id === payload.id);
        if (index !== -1) {
          state.files[index] = payload;
        }
        if (state.currentFile?.id === payload.id) {
          state.currentFile = payload;
        }
      })
      .addCase(createFile.fulfilled, (state, action) => {
        const payload = action.payload;
        state.files.push(payload);
        state.activeTabId = payload.id;
        state.currentFile = payload;
      })
      .addCase(deleteFile.fulfilled, (state, action) => {
        state.files = state.files.filter((f) => f.id !== action.payload);
        if (state.activeTabId === action.payload) {
          state.activeTabId = state.files[0]?.id || null;
          state.currentFile = state.files[0] || null;
        }
      });
  },
});

export const { setActiveTab, updateFileContent, clearEditor } = editorSlice.actions;

export default editorSlice.reducer;