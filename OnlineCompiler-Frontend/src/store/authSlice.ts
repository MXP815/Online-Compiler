import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { authApi } from '@/api/auth';
import { storage } from '@/utils/storage';
import type { LoginRequest, RegisterRequest } from '@/types/api';
import type { User } from '@/types/model';

interface AuthState {
  user: User | null;
  token: string | null;
  isLoading: boolean;
  error: string | null;
}

const initialState: AuthState = {
  user: storage.getUser(),
  token: storage.getToken(),
  isLoading: false,
  error: null,
};

export const login = createAsyncThunk('auth/login', async (data: LoginRequest) => {
  const response = await authApi.login(data);
  return response;
});

export const register = createAsyncThunk('auth/register', async (data: RegisterRequest) => {
  const response = await authApi.register(data);
  return response;
});

export const logout = createAsyncThunk('auth/logout', async () => {
  storage.clear();
});

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(login.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(login.fulfilled, (state, action) => {
        state.isLoading = false;
        const accessToken = action.payload.accessToken;
        state.user = {
          id: String(action.payload.userId),
          username: action.payload.username,
          email: action.payload.email,
          createdAt: new Date().toISOString(),
        };
        state.token = accessToken;
        storage.setUser(state.user);
        if (accessToken) {
          storage.setToken(accessToken);
        }
      })
      .addCase(login.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message || '登录失败';
      })
      .addCase(register.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(register.fulfilled, (state, action) => {
        state.isLoading = false;
        const accessToken = action.payload.accessToken;
        state.user = {
          id: String(action.payload.userId),
          username: action.payload.username,
          email: action.payload.email,
          createdAt: new Date().toISOString(),
        };
        state.token = accessToken;
        storage.setUser(state.user);
        if (accessToken) {
          storage.setToken(accessToken);
        }
      })
      .addCase(register.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message || '注册失败';
      })
      .addCase(logout.fulfilled, (state) => {
        state.user = null;
        state.token = null;
      });
  },
});

export default authSlice.reducer;