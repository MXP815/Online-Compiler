export interface WebSocketMessage {
  type: string;
  payload?: any;
}

export interface JoinMessage {
  type: 'join';
  projectId: string;
  userId: string;
  username: string;
}

export interface LeaveMessage {
  type: 'leave';
  userId: string;
}

export interface CursorMessage {
  type: 'cursor';
  userId: string;
  position: { line: number; column: number };
}

export interface ChangeMessage {
  type: 'change';
  userId: string;
  delta: any;
}

export interface SyncMessage {
  type: 'sync';
  content: string;
}