import { configureStore } from '@reduxjs/toolkit';
import enseignantsSlice from './slices/enseignantsSlice';
import matieresSlice from './slices/matieresSlice';
import epreuvesSlice from './slices/epreuvesSlice';
import seancesSlice from './slices/seancesSlice';
import voeuxSlice from './slices/voeuxSlice';
import calendriersSlice from './slices/calendriersSlice';
import responsablesSlice from './slices/responsablesSlice';
import professorSlice from './slices/professorSlice';

export const store = configureStore({
  reducer: {
    enseignants: enseignantsSlice,
    matieres: matieresSlice,
    epreuves: epreuvesSlice,
    seances: seancesSlice,
    voeux: voeuxSlice,
    calendriers: calendriersSlice,
    responsables: responsablesSlice,
    professor: professorSlice,
  },
});