export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  refreshToken: string;
  userId: number;
  username: string;
  email: string;
  role: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errorCode: string | null;
  timestamp: number;
}

export interface LoginResponse extends ApiResponse<AuthResponse> {}

export interface CreateProjectRequest {
  name: string;
  description?: string;
  language: string;
}

export interface UpdateProjectRequest {
  name?: string;
  description?: string;
}

export interface CreateFileRequest {
  name: string;
  path: string;
  content?: string;
  language: string;
}

export interface UpdateFileRequest {
  content?: string;
  name?: string;
  path?: string;
}

export interface CompileRequest {
  projectId: string;
  mainFileId: string;
  language: string;
  compileArgs?: string;
  runArgs?: string;
  input?: string;
  run?: boolean;
  timeout?: number;
  memoryLimit?: number;
}

export interface User {
  id: string;
  username: string;
  email: string;
  createdAt: string;
}

export interface UserResponse {
  id: number;
  username: string;
  email: string;
  avatarUrl?: string;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateUserRequest {
  username?: string;
  email?: string;
}

export interface ChangePasswordRequest {
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
}