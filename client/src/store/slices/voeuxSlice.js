import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';
import authService from '../../services/authService';

const API_BASE_URL = 'http://localhost:8080/api';

// Ensure axios interceptor is set up for this slice
axios.interceptors.request.use(
  (config) => {
    const headers = authService.getAuthHeaders();
    if (headers.Authorization) {
      config.headers.Authorization = headers.Authorization;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

axios.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      authService.logout();
      window.location.href = '/';
    }
    return Promise.reject(error);
  }
);

export const fetchVoeux = createAsyncThunk(
  'voeux/fetchVoeux',
  async (_, { rejectWithValue }) => {
    try {
      const response = await axios.get(`${API_BASE_URL}/voeux`);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const createVoeu = createAsyncThunk(
  'voeux/createVoeu',
  async (voeu, { rejectWithValue }) => {
    try {
      const response = await axios.post(`${API_BASE_URL}/voeux`, voeu);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const updateVoeu = createAsyncThunk(
  'voeux/updateVoeu',
  async ({ id, voeu }, { rejectWithValue }) => {
    try {
      const response = await axios.put(`${API_BASE_URL}/voeux/${id}`, voeu);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const deleteVoeu = createAsyncThunk(
  'voeux/deleteVoeu',
  async (id, { rejectWithValue }) => {
    try {
      await axios.delete(`${API_BASE_URL}/voeux/${id}`);
      return id;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const approveVoeu = createAsyncThunk(
  'voeux/approveVoeu',
  async (id, { rejectWithValue }) => {
    try {
      const response = await axios.put(`${API_BASE_URL}/voeux/${id}/approve`);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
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
        state.error = null;
      })
      .addCase(fetchVoeux.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload || [];
        state.error = null;
      })
      .addCase(fetchVoeux.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      })
      .addCase(createVoeu.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createVoeu.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list.push(action.payload);
        state.error = null;
      })
      .addCase(createVoeu.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      })
      .addCase(updateVoeu.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(updateVoeu.fulfilled, (state, action) => {
        state.status = 'succeeded';
        const index = state.list.findIndex((v) => v.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
        state.error = null;
      })
      .addCase(updateVoeu.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      })
      .addCase(deleteVoeu.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteVoeu.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = state.list.filter((v) => v.id !== action.payload);
        state.error = null;
      })
      .addCase(deleteVoeu.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      })
      .addCase(approveVoeu.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(approveVoeu.fulfilled, (state, action) => {
        state.status = 'succeeded';
        const index = state.list.findIndex((v) => v.id === action.payload.id);
        if (index !== -1) {
          state.list[index] = action.payload;
        }
        state.error = null;
      })
      .addCase(approveVoeu.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      });
  },
});

export default voeuxSlice.reducer;