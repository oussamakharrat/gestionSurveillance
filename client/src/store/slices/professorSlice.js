import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';
import authService from '../../services/authService';

const API_BASE_URL = 'http://localhost:8080/api';

// Ensure axios interceptor is set up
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

export const fetchProfessorInfo = createAsyncThunk(
  'professor/fetchProfessorInfo',
  async (_, { rejectWithValue }) => {
    try {
      const response = await axios.get(`${API_BASE_URL}/enseignants/me/charge-surveillance`);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

const professorSlice = createSlice({
  name: 'professor',
  initialState: {
    enseignant: null,
    chargeSurveillance: 0,
    chargeEnseignement: 0,
    voeuxActifs: 0,
    status: 'idle',
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchProfessorInfo.pending, (state) => {
        state.status = 'loading';
        state.error = null;
      })
      .addCase(fetchProfessorInfo.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.enseignant = action.payload.enseignant;
        state.chargeSurveillance = action.payload.chargeSurveillance ?? 0;
        state.chargeEnseignement = action.payload.chargeEnseignement ?? 0;
        state.voeuxActifs = action.payload.voeuxActifs ?? 0;
        state.error = null;
      })
      .addCase(fetchProfessorInfo.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.payload || action.error.message;
      });
  },
});

export default professorSlice.reducer;

