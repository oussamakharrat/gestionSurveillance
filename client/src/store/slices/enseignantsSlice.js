import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchEnseignants = createAsyncThunk(
  'enseignants/fetchEnseignants',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/enseignants`);
    return response.data;
  }
);

export const createEnseignant = createAsyncThunk(
  'enseignants/createEnseignant',
  async (enseignant) => {
    const response = await axios.post(`${API_BASE_URL}/enseignants`, enseignant);
    return response.data;
  }
);

export const updateEnseignant = createAsyncThunk(
  'enseignants/updateEnseignant',
  async ({ id, enseignant }) => {
    const response = await axios.put(`${API_BASE_URL}/enseignants/${id}`, enseignant);
    return response.data;
  }
);

export const deleteEnseignant = createAsyncThunk(
  'enseignants/deleteEnseignant',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/enseignants/${id}`);
    return id;
  }
);

const enseignantsSlice = createSlice({
  name: 'enseignants',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchEnseignants.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEnseignants.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchEnseignants.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createEnseignant.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateEnseignant.fulfilled, (state, action) => {
        const index = state.list.findIndex((e) => e.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteEnseignant.fulfilled, (state, action) => {
        state.list = state.list.filter((e) => e.id !== action.payload);
      });
  },
});

export default enseignantsSlice.reducer;