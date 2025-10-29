import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchVoeux = createAsyncThunk(
  'voeux/fetchVoeux',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/voeux`);
    return response.data;
  }
);

export const createVoeu = createAsyncThunk(
  'voeux/createVoeu',
  async (voeu) => {
    const response = await axios.post(`${API_BASE_URL}/voeux`, voeu);
    return response.data;
  }
);

export const updateVoeu = createAsyncThunk(
  'voeux/updateVoeu',
  async ({ id, voeu }) => {
    const response = await axios.put(`${API_BASE_URL}/voeux/${id}`, voeu);
    return response.data;
  }
);

export const deleteVoeu = createAsyncThunk(
  'voeux/deleteVoeu',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/voeux/${id}`);
    return id;
  }
);

const voeuxSlice = createSlice({
  name: 'voeux',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchVoeux.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchVoeux.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchVoeux.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createVoeu.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateVoeu.fulfilled, (state, action) => {
        const index = state.list.findIndex((v) => v.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteVoeu.fulfilled, (state, action) => {
        state.list = state.list.filter((v) => v.id !== action.payload);
      });
  },
});

export default voeuxSlice.reducer;