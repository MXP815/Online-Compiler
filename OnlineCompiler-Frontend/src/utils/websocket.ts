import { io, Socket } from 'socket.io-client';

declare const importMeta: {
  env: {
    VITE_WS_BASE?: string;
  };
};

const WS_BASE = importMeta.env.VITE_WS_BASE || 'ws://localhost:8081/ws';

class WebSocketManager {
  private socket: Socket | null = null;
  private listeners: Map<string, Set<(data: any) => void>> = new Map();

  connect(projectId: string, token: string): Promise<void> {
    return new Promise((resolve, reject) => {
      if (this.socket?.connected) {
        this.socket.disconnect();
      }

      this.socket = io(`${WS_BASE}/collaboration`, {
        query: {
          projectId,
          token,
        },
        transports: ['websocket'],
      });

      this.socket.on('connect', () => {
        resolve();
      });

      this.socket.on('connect_error', (error) => {
        reject(error);
      });

      this.socket.onAny((event, ...args) => {
        const handlers = this.listeners.get(event);
        if (handlers) {
          handlers.forEach((handler) => handler(args[0]));
        }
      });
    });
  }

  disconnect(): void {
    if (this.socket) {
      this.socket.disconnect();
      this.socket = null;
    }
  }

  send(event: string, data: any): void {
    this.socket?.emit(event, data);
  }

  on(event: string, handler: (data: any) => void): void {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, new Set());
    }
    this.listeners.get(event)?.add(handler);
  }

  off(event: string, handler: (data: any) => void): void {
    this.listeners.get(event)?.delete(handler);
  }

  isConnected(): boolean {
    return this.socket?.connected || false;
  }
}

export const websocketManager = new WebSocketManager();