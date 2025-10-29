import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchMatieres = createAsyncThunk(
  'matieres/fetchMatieres',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/matieres`);
    return response.data;
  }
);

export const createMatiere = createAsyncThunk(
  'matieres/createMatiere',
  async (matiere) => {
    const response = await axios.post(`${API_BASE_URL}/matieres`, matiere);
    return response.data;
  }
);

export const updateMatiere = createAsyncThunk(
  'matieres/updateMatiere',
  async ({ id, matiere }) => {
    const response = await axios.put(`${API_BASE_URL}/matieres/${id}`, matiere);
    return response.data;
  }
);

export const deleteMatiere = createAsyncThunk(
  'matieres/deleteMatiere',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/matieres/${id}`);
    return id;
  }
);

const matieresSlice = createSlice({
  name: 'matieres',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchMatieres.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchMatieres.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchMatieres.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createMatiere.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateMatiere.fulfilled, (state, action) => {
        const index = state.list.findIndex((m) => m.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteMatiere.fulfilled, (state, action) => {
        state.list = state.list.filter((m) => m.id !== action.payload);
      });
  },
});

export default matieresSlice.reducer;