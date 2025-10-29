const Navbar = ({ onNavigate, currentView }) => {
  const navItems = [
    { key: 'dashboard', label: 'Dashboard', icon: '📊' },
    { key: 'enseignants', label: 'Enseignants', icon: '👨‍🏫' },
    { key: 'matieres', label: 'Matières', icon: '📚' },
    { key: 'epreuves', label: 'Épreuves', icon: '📝' },
    { key: 'seances', label: 'Séances', icon: '⏰' },
    { key: 'voeux', label: 'Vœux', icon: '🎯' },
    { key: 'calendriers', label: 'Calendriers', icon: '📅' },
    { key: 'responsables', label: 'Responsables', icon: '👔' },
    { key: 'surveillance', label: 'Surveillance', icon: '👁️' },
  ]

  return (
    <nav className="bg-slate-800 text-white shadow-lg">
      <div className="container mx-auto px-6">
        <div className="flex justify-between items-center py-4">
          <div
              className="text-2xl font-bold cursor-pointer hover:text-slate-300 transition-colors duration-200 flex items-center space-x-2"
            onClick={() => onNavigate('dashboard')}
          >
            <span className="text-3xl">🎓</span>
            <span className="hidden sm:inline">Gestion Surveillance</span>
            <span className="sm:hidden">GS</span>
          </div>
          <div className="hidden lg:flex space-x-1">
            {navItems.map((item) => (
              <button
                key={item.key}
                onClick={() => onNavigate(item.key)}
                className={`px-4 py-2 rounded-lg transition-all duration-200 flex items-center space-x-2 font-medium ${
                  currentView === item.key
                    ? 'bg-slate-700 text-white shadow-lg transform scale-105'
                    : 'hover:bg-slate-700 text-slate-200 hover:text-white'
                }`}
              >
                <span>{item.icon}</span>
                <span className="hidden xl:inline">{item.label}</span>
              </button>
            ))}
          </div>
          <div className="lg:hidden">
            <select
              value={currentView}
              onChange={(e) => onNavigate(e.target.value)}
              className="bg-slate-700 text-white px-3 py-2 rounded-lg border border-slate-600 focus:outline-none focus:ring-2 focus:ring-slate-500"
            >
              {navItems.map((item) => (
                <option key={item.key} value={item.key}>
                  {item.icon} {item.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>
    </nav>
  )
}

export default Navbar