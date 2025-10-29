import { useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import Navbar from './components/Navbar'
import Dashboard from './components/Dashboard'
import Enseignants from './components/Enseignants'
import Matieres from './components/Matieres'
import Epreuves from './components/Epreuves'
import Seances from './components/Seances'
import Voeux from './components/Voeux'
import Calendriers from './components/Calendriers'
import Responsables from './components/Responsables'
import SurveillanceAssignment from './components/SurveillanceAssignment'
import { fetchEnseignants } from './store/slices/enseignantsSlice'
import { fetchMatieres } from './store/slices/matieresSlice'
import { fetchEpreuves } from './store/slices/epreuvesSlice'
import { fetchSeances } from './store/slices/seancesSlice'
import { fetchVoeux } from './store/slices/voeuxSlice'
import { fetchCalendriers } from './store/slices/calendriersSlice'
import { fetchResponsables } from './store/slices/responsablesSlice'

function App() {
  const dispatch = useDispatch()
  const [currentView, setCurrentView] = useState('dashboard')

  useEffect(() => {
    dispatch(fetchEnseignants())
    dispatch(fetchMatieres())
    dispatch(fetchEpreuves())
    dispatch(fetchSeances())
    dispatch(fetchVoeux())
    dispatch(fetchCalendriers())
    dispatch(fetchResponsables())
  }, [dispatch])

  const renderView = () => {
    switch (currentView) {
      case 'dashboard':
        return <Dashboard />
      case 'enseignants':
        return <Enseignants />
      case 'matieres':
        return <Matieres />
      case 'epreuves':
        return <Epreuves />
      case 'seances':
        return <Seances />
      case 'voeux':
        return <Voeux />
      case 'calendriers':
        return <Calendriers />
      case 'responsables':
        return <Responsables />
      case 'surveillance':
        return <SurveillanceAssignment />
      default:
        return <Dashboard />
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-100">
      <Navbar onNavigate={setCurrentView} currentView={currentView} />
      <main className="container mx-auto px-6 py-8 max-w-7xl">
        <div className="animate-fade-in">
          {renderView()}
        </div>
      </main>
    </div>
  )
}

export default App
