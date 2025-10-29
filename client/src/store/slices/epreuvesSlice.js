import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchEpreuves = createAsyncThunk(
  'epreuves/fetchEpreuves',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/epreuves`);
    return response.data;
  }
);

export const createEpreuve = createAsyncThunk(
  'epreuves/createEpreuve',
  async (epreuve) => {
    const response = await axios.post(`${API_BASE_URL}/epreuves`, epreuve);
    return response.data;
  }
);

export const updateEpreuve = createAsyncThunk(
  'epreuves/updateEpreuve',
  async ({ id, epreuve }) => {
    const response = await axios.put(`${API_BASE_URL}/epreuves/${id}`, epreuve);
    return response.data;
  }
);

export const deleteEpreuve = createAsyncThunk(
  'epreuves/deleteEpreuve',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/epreuves/${id}`);
    return id;
  }
);

const epreuvesSlice = createSlice({
  name: 'epreuves',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchEpreuves.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEpreuves.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchEpreuves.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createEpreuve.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateEpreuve.fulfilled, (state, action) => {
        const index = state.list.findIndex((e) => e.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteEpreuve.fulfilled, (state, action) => {
        state.list = state.list.filter((e) => e.id !== action.payload);
      });
  },
});

export default epreuvesSlice.reducer;