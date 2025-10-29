import { useSelector } from 'react-redux'
import { Bar, Pie } from 'react-chartjs-2'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
} from 'chart.js'

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
)

const Dashboard = () => {
  const enseignants = useSelector((state) => state.enseignants.list)
  const matieres = useSelector((state) => state.matieres.list)
  const epreuves = useSelector((state) => state.epreuves.list)
  const seances = useSelector((state) => state.seances.list)
  const voeux = useSelector((state) => state.voeux.list)
  const calendriers = useSelector((state) => state.calendriers.list)
  const responsables = useSelector((state) => state.responsables.list)

  const stats = [
    { title: 'Enseignants', value: enseignants.length, icon: '👨‍🏫', color: 'from-slate-600 to-slate-700', bgColor: 'bg-slate-50' },
    { title: 'Matières', value: matieres.length, icon: '📚', color: 'from-emerald-600 to-emerald-700', bgColor: 'bg-emerald-50' },
    { title: 'Épreuves', value: epreuves.length, icon: '📝', color: 'from-teal-600 to-teal-700', bgColor: 'bg-teal-50' },
    { title: 'Séances', value: seances.length, icon: '⏰', color: 'from-amber-600 to-amber-700', bgColor: 'bg-amber-50' },
    { title: 'Vœux', value: voeux.length, icon: '🎯', color: 'from-orange-600 to-orange-700', bgColor: 'bg-orange-50' },
    { title: 'Calendriers', value: calendriers.length, icon: '📅', color: 'from-cyan-600 to-cyan-700', bgColor: 'bg-cyan-50' },
    { title: 'Responsables', value: responsables.length, icon: '👔', color: 'from-stone-600 to-stone-700', bgColor: 'bg-stone-50' },
  ]

  const barData = {
    labels: ['Enseignants', 'Matières', 'Épreuves', 'Séances', 'Vœux', 'Calendriers', 'Responsables'],
    datasets: [
      {
        label: 'Nombre',
        data: [enseignants.length, matieres.length, epreuves.length, seances.length, voeux.length, calendriers.length, responsables.length],
        backgroundColor: 'linear-gradient(135deg, #475569 0%, #334155 100%)',
        borderColor: '#475569',
        borderWidth: 1,
        borderRadius: 8,
        borderSkipped: false,
      },
    ],
  }

  const pieData = {
    labels: ['Enseignants', 'Matières', 'Épreuves', 'Séances', 'Vœux', 'Calendriers', 'Responsables'],
    datasets: [
      {
        data: [enseignants.length, matieres.length, epreuves.length, seances.length, voeux.length, calendriers.length, responsables.length],
        backgroundColor: [
          '#475569', '#059669', '#0d9488', '#f59e0b', '#ea580c', '#0891b2', '#78716c'
        ],
        borderWidth: 2,
        borderColor: '#ffffff',
        hoverBorderWidth: 3,
      },
    ],
  }

  const barOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: 'top',
      },
      title: {
        display: true,
        text: 'Statistiques du Système',
        font: {
          size: 16,
          weight: 'bold'
        }
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        grid: {
          color: 'rgba(0, 0, 0, 0.1)',
        },
      },
      x: {
        grid: {
          display: false,
        },
      },
    },
  }

  const pieOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          padding: 20,
          usePointStyle: true,
        },
      },
      title: {
        display: true,
        text: 'Répartition des Données',
        font: {
          size: 16,
          weight: 'bold'
        }
      },
    },
  }

  return (
    <div className="space-y-8">
      <div className="text-center mb-12">
        <h1 className="text-4xl font-bold text-gray-900 mb-2">Tableau de Bord</h1>
        <p className="text-lg text-gray-600">Aperçu général du système de gestion de surveillance d'examens</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        {stats.map((stat, index) => (
          <div key={index} className={`${stat.bgColor} p-6 rounded-2xl shadow-lg hover:shadow-xl transition-all duration-300 transform hover:-translate-y-1 border border-gray-100`}>
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 mb-1">{stat.title}</p>
                <p className={`text-3xl font-bold bg-gradient-to-r ${stat.color} bg-clip-text text-transparent`}>
                  {stat.value}
                </p>
              </div>
              <div className="text-4xl opacity-80">{stat.icon}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-2 gap-8 mt-12">
        <div className="bg-white p-8 rounded-2xl shadow-xl border border-gray-100">
          <div className="flex items-center mb-6">
            <div className="w-10 h-10 bg-slate-700 rounded-lg flex items-center justify-center mr-3">
              <span className="text-white font-bold">📊</span>
            </div>
            <h2 className="text-2xl font-bold text-gray-900">Statistiques Détaillées</h2>
          </div>
          <Bar data={barData} options={barOptions} />
        </div>

        <div className="bg-white p-8 rounded-2xl shadow-xl border border-gray-100">
          <div className="flex items-center mb-6">
            <div className="w-10 h-10 bg-slate-700 rounded-lg flex items-center justify-center mr-3">
              <span className="text-white font-bold">🥧</span>
            </div>
            <h2 className="text-2xl font-bold text-gray-900">Répartition Globale</h2>
          </div>
          <Pie data={pieData} options={pieOptions} />
        </div>
      </div>

      <div className="bg-gradient-to-r from-slate-700 via-slate-600 to-slate-700 p-8 rounded-2xl shadow-xl text-white mt-12">
        <div className="text-center">
          <h3 className="text-2xl font-bold mb-4">🎓 Système de Gestion de Surveillance d'Examens</h3>
          <p className="text-lg opacity-90">
            Gérez efficacement les enseignants, matières, épreuves, séances d'examen et l'assignation automatique des surveillants.
          </p>
        </div>
      </div>
    </div>
  )
}

export default Dashboard