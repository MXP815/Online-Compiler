import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { projectApi } from '@/api/project';
import type { CreateProjectRequest, UpdateProjectRequest } from '@/types/api';
import type { Project } from '@/types/model';

interface ProjectState {
  projects: Project[];
  currentProject: Project | null;
  isLoading: boolean;
  error: string | null;
}

const initialState: ProjectState = {
  projects: [],
  currentProject: null,
  isLoading: false,
  error: null,
};

export const fetchProjects = createAsyncThunk('project/fetchProjects', async () => {
  return projectApi.getAll();
});

export const fetchProjectById = createAsyncThunk('project/fetchProjectById', async (id: string) => {
  return projectApi.getById(id);
});

export const createProject = createAsyncThunk('project/createProject', async (data: CreateProjectRequest) => {
  return projectApi.create(data);
});

export const updateProject = createAsyncThunk('project/updateProject', async ({ id, data }: { id: string; data: UpdateProjectRequest }) => {
  return projectApi.update(id, data);
});

export const deleteProject = createAsyncThunk('project/deleteProject', async (id: string) => {
  await projectApi.delete(id);
  return id;
});

const projectSlice = createSlice({
  name: 'project',
  initialState,
  reducers: {
    setCurrentProject: (state, action) => {
      state.currentProject = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchProjects.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchProjects.fulfilled, (state, action) => {
        state.isLoading = false;
        state.projects = action.payload || [];
      })
      .addCase(fetchProjects.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message || '获取项目列表失败';
      })
      .addCase(fetchProjectById.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchProjectById.fulfilled, (state, action) => {
        state.isLoading = false;
        state.currentProject = action.payload || null;
      })
      .addCase(fetchProjectById.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message || '获取项目详情失败';
      })
      .addCase(createProject.fulfilled, (state, action) => {
        state.projects.push(action.payload);
      })
      .addCase(updateProject.fulfilled, (state, action) => {
        const payload = action.payload;
        const index = state.projects.findIndex((p) => p.id === payload.id);
        if (index !== -1) {
          state.projects[index] = payload;
        }
        if (state.currentProject?.id === payload.id) {
          state.currentProject = payload;
        }
      })
      .addCase(deleteProject.fulfilled, (state, action) => {
        state.projects = state.projects.filter((p) => p.id !== action.payload);
        if (state.currentProject?.id === action.payload) {
          state.currentProject = null;
        }
      });
  },
});

export const { setCurrentProject } = projectSlice.actions;

export default projectSlice.reducer;