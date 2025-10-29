import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchCalendriers = createAsyncThunk(
  'calendriers/fetchCalendriers',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/calendriers`);
    return response.data;
  }
);

export const createCalendrier = createAsyncThunk(
  'calendriers/createCalendrier',
  async (calendrier) => {
    const response = await axios.post(`${API_BASE_URL}/calendriers`, calendrier);
    return response.data;
  }
);

export const updateCalendrier = createAsyncThunk(
  'calendriers/updateCalendrier',
  async ({ id, calendrier }) => {
    const response = await axios.put(`${API_BASE_URL}/calendriers/${id}`, calendrier);
    return response.data;
  }
);

export const deleteCalendrier = createAsyncThunk(
  'calendriers/deleteCalendrier',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/calendriers/${id}`);
    return id;
  }
);

const calendriersSlice = createSlice({
  name: 'calendriers',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchCalendriers.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchCalendriers.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchCalendriers.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createCalendrier.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateCalendrier.fulfilled, (state, action) => {
        const index = state.list.findIndex((c) => c.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteCalendrier.fulfilled, (state, action) => {
        state.list = state.list.filter((c) => c.id !== action.payload);
      });
  },
});

export default calendriersSlice.reducer;