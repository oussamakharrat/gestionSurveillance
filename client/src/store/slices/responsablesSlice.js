import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const fetchResponsables = createAsyncThunk(
  'responsables/fetchResponsables',
  async () => {
    const response = await axios.get(`${API_BASE_URL}/responsables`);
    return response.data;
  }
);

export const createResponsable = createAsyncThunk(
  'responsables/createResponsable',
  async (responsable) => {
    const response = await axios.post(`${API_BASE_URL}/responsables`, responsable);
    return response.data;
  }
);

export const updateResponsable = createAsyncThunk(
  'responsables/updateResponsable',
  async ({ id, responsable }) => {
    const response = await axios.put(`${API_BASE_URL}/responsables/${id}`, responsable);
    return response.data;
  }
);

export const deleteResponsable = createAsyncThunk(
  'responsables/deleteResponsable',
  async (id) => {
    await axios.delete(`${API_BASE_URL}/responsables/${id}`);
    return id;
  }
);

const responsablesSlice = createSlice({
  name: 'responsables',
  initialState: {
    list: [],
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchResponsables.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchResponsables.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchResponsables.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(createResponsable.fulfilled, (state, action) => {
        state.list.push(action.payload);
      })
      .addCase(updateResponsable.fulfilled, (state, action) => {
        const index = state.list.findIndex((r) => r.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
      })
      .addCase(deleteResponsable.fulfilled, (state, action) => {
        state.list = state.list.filter((r) => r.id !== action.payload);
      });
  },
});

export default responsablesSlice.reducer;