import { useAuth } from '../contexts/AuthContext'

const Navbar = ({ onNavigate, currentView }) => {
  const { logout } = useAuth()
  const navItems = [
    { key: 'timetable', label: 'Emploi du Temps', icon: '📅' },
    { key: 'profile', label: 'Profil', icon: '👤' },
  ]

  return (
    <header className="border-b border-slate-200 bg-white">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="flex h-16 items-center justify-between">
          <div
            className="flex cursor-pointer items-center gap-3"
            onClick={() => onNavigate('timetable')}
          >
            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-indigo-600 text-lg font-semibold text-white">
              GS
            </div>
            <div className="hidden sm:block">
              <p className="text-sm font-semibold text-slate-900">Gestion Surveillance</p>
              <p className="text-xs text-slate-500">Service examens</p>
            </div>
          </div>

          <div className="hidden lg:flex items-center gap-1">
            {navItems.map((item) => {
              const isActive = currentView === item.key
              return (
                <button
                  key={item.key}
                  onClick={() => onNavigate(item.key)}
                  className={`inline-flex items-center rounded-md px-3 py-2 text-sm font-medium transition ${
                    isActive
                      ? 'bg-indigo-50 text-indigo-600 ring-1 ring-inset ring-indigo-200'
                      : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                  }`}
                >
                  <span className="mr-2">{item.icon}</span>
                  {item.label}
                </button>
              )
            })}
          </div>

          <div className="hidden lg:flex items-center">
            <button
              onClick={logout}
              className="inline-flex items-center rounded-md bg-white px-3 py-2 text-sm font-medium text-slate-700 ring-1 ring-slate-200 hover:bg-slate-50"
            >
              Déconnexion
            </button>
          </div>

          <div className="flex items-center gap-2 lg:hidden">
            <select
              value={currentView}
              onChange={(e) => onNavigate(e.target.value)}
              className="rounded-md border-slate-300 text-sm text-slate-700 focus:border-indigo-500 focus:ring-indigo-500"
            >
              {navItems.map((item) => (
                <option key={item.key} value={item.key}>
                  {item.icon} {item.label}
                </option>
              ))}
            </select>
            <button
              onClick={logout}
              className="inline-flex items-center rounded-md bg-indigo-600 px-3 py-2 text-sm font-semibold text-white shadow hover:bg-indigo-500"
            >
              Déconnexion
            </button>
          </div>
        </div>
      </div>
    </header>
  )
}

export default Navbar