export interface User {
  id: string;
  username: string;
  email: string;
  createdAt: string;
}

export interface Project {
  id: string;
  name: string;
  description: string;
  language: string;
  createdAt: string;
  updatedAt: string;
  ownerId: string;
  collaborators: User[];
}

export interface File {
  id: string;
  name: string;
  path: string;
  content: string;
  language: string;
  projectId: string;
  createdAt: string;
  updatedAt: string;
  size?: number;
}

export interface CompileResult {
  taskId: string;
  projectId: number;
  fileId: number;
  status: string;
  compileOutput: string;
  executionOutput: string;
  errorOutput: string | null;
  exitCode: number;
  executionTime: number;
  memoryUsage: number;
  createdAt: string;
  completedAt: string;
  errorMessage: string | null;
}

export interface Collaborator {
  userId: string;
  username: string;
  cursorPosition: { line: number; column: number } | null;
  isOnline: boolean;
}

export interface CollaborationMessage {
  type: 'join' | 'leave' | 'cursor' | 'change' | 'sync';
  userId: string;
  username: string;
  data: any;
  timestamp: number;
}