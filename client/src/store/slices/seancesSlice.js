import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchSeances = createAsyncThunk(
  'seances/fetchSeances',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/seances`);
    return response.data;
  }
);

export const createSeance = createAsyncThunk(
  'seances/createSeance',
  async (seance) => {
    const response = await axios.post(`${API_BASE_URL}/seances`, seance);
    return response.data;
  }
);

export const updateSeance = createAsyncThunk(
  'seances/updateSeance',
  async ({ id, seance }) => {
    const response = await axios.put(`${API_BASE_URL}/seances/${id}`, seance);
    return response.data;
  }
);

export const deleteSeance = createAsyncThunk(
  'seances/deleteSeance',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/seances/${id}`);
    return id;
  }
);

const seancesSlice = createSlice({
  name: 'seances',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchSeances.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchSeances.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchSeances.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createSeance.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateSeance.fulfilled, (state, action) => {
        const index = state.list.findIndex((s) => s.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteSeance.fulfilled, (state, action) => {
        state.list = state.list.filter((s) => s.id !== action.payload);
      });
  },
});

export default seancesSlice.reducer;