import { useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './contexts/AuthContext'
import Login from './components/Login'
import Signup from './components/Signup'
import Navbar from './components/Navbar'
import VoeuxTimetable from './components/VoeuxTimetable'
import Profile from './components/Profile'
import { fetchVoeux } from './store/slices/voeuxSlice'

function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth()

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-lg">Loading...</div>
      </div>
    )
  }

  return isAuthenticated ? children : <Navigate to="/login" />
}

function AppContent() {
  const { isAuthenticated } = useAuth()
  const dispatch = useDispatch()

  useEffect(() => {
    if (isAuthenticated) {
      dispatch(fetchVoeux())
    }
  }, [dispatch, isAuthenticated])

  // Set title for login/signup routes
  useEffect(() => {
    const path = window.location.pathname
    if (path === '/login') {
      document.title = 'Login - Exam Surveillance'
    } else if (path === '/signup') {
      document.title = 'Signup - Exam Surveillance'
    }
  }, [])

  return (
    <Routes>
      <Route path="/login" element={isAuthenticated ? <Navigate to="/" /> : <Login />} />
      <Route path="/signup" element={isAuthenticated ? <Navigate to="/" /> : <Signup />} />
      <Route path="/" element={
        <ProtectedRoute>
          <MainApp />
        </ProtectedRoute>
      } />
      <Route path="*" element={<Navigate to="/" />} />
    </Routes>
  )
}

function MainApp() {
  const [currentView, setCurrentView] = useState('timetable')

  useEffect(() => {
    const titles = {
      timetable: 'Timetable - Exam Surveillance',
      profile: 'Profile - Exam Surveillance'
    }
    document.title = titles[currentView] || 'Exam Surveillance'
  }, [currentView])

  const renderView = () => {
    switch (currentView) {
      case 'timetable':
        return <VoeuxTimetable />
      case 'profile':
        return <Profile />
      default:
        return <VoeuxTimetable />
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

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  )
}

export default App
