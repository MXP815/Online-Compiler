import { createSlice } from '@reduxjs/toolkit';
import type { Collaborator } from '@/types/model';

interface CollaborationState {
  collaborators: Collaborator[];
  isConnected: boolean;
  error: string | null;
}

const initialState: CollaborationState = {
  collaborators: [],
  isConnected: false,
  error: null,
};

const collaborationSlice = createSlice({
  name: 'collaboration',
  initialState,
  reducers: {
    addCollaborator: (state, action) => {
      const existing = state.collaborators.find((c) => c.userId === action.payload.userId);
      if (!existing) {
        state.collaborators.push(action.payload);
      }
    },
    removeCollaborator: (state, action) => {
      state.collaborators = state.collaborators.filter((c) => c.userId !== action.payload);
    },
    updateCollaboratorCursor: (state, action) => {
      const { userId, position } = action.payload;
      const collaborator = state.collaborators.find((c) => c.userId === userId);
      if (collaborator) {
        collaborator.cursorPosition = position;
      }
    },
    toggleCollaboratorOnline: (state, action) => {
      const { userId, isOnline } = action.payload;
      const collaborator = state.collaborators.find((c) => c.userId === userId);
      if (collaborator) {
        collaborator.isOnline = isOnline;
      }
    },
    setConnected: (state, action) => {
      state.isConnected = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
    },
    clearCollaborators: (state) => {
      state.collaborators = [];
      state.isConnected = false;
      state.error = null;
    },
  },
});

export const {
  addCollaborator,
  removeCollaborator,
  updateCollaboratorCursor,
  toggleCollaboratorOnline,
  setConnected,
  setError,
  clearCollaborators,
} = collaborationSlice.actions;

export default collaborationSlice.reducer;