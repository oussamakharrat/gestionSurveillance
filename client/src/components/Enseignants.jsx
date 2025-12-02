import { useState, useEffect } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { fetchEnseignants, createEnseignant, updateEnseignant, deleteEnseignant, downloadTeachersPdf } from '../store/slices/enseignantsSlice'

const Enseignants = () => {
  const dispatch = useDispatch()
  const enseignants = useSelector((state) => state.enseignants.list)
  const status = useSelector((state) => state.enseignants.status)
  const [formData, setFormData] = useState({ nom: '', prenom: '', email: '', grade: '', chargeEnseignement: 0 })
  const [editingId, setEditingId] = useState(null)

  useEffect(() => {
    if (status === 'idle') {
      dispatch(fetchEnseignants())
    }
  }, [status, dispatch])

  const handleSubmit = (e) => {
    e.preventDefault()
    if (editingId) {
      dispatch(updateEnseignant({ id: editingId, enseignant: formData }))
      setEditingId(null)
    } else {
      dispatch(createEnseignant(formData))
    }
    setFormData({ nom: '', prenom: '', email: '', grade: '', chargeEnseignement: 0 })
  }

  const handleEdit = (enseignant) => {
    setFormData(enseignant)
    setEditingId(enseignant.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteEnseignant(id))
  }

  const handleDownloadPdf = () => {
    dispatch(downloadTeachersPdf()).then((action) => {
      if (action.payload) {
        const url = window.URL.createObjectURL(new Blob([action.payload]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', 'teachers.pdf')
        document.body.appendChild(link)
        link.click()
        link.remove()
      }
    })
  }

  return (
    <div className="space-y-8">
      <div className="text-center mb-8">
        <h1 className="text-4xl font-bold text-gray-900 mb-2 flex items-center justify-center">
          <span className="text-5xl mr-4">👨‍🏫</span>
          Gestion des Enseignants
        </h1>
        <p className="text-lg text-gray-600">Administrer les enseignants du système</p>
      </div>

      <div className="card">
        <div className="flex items-center mb-6">
          <div className="w-12 h-12 bg-slate-700 rounded-xl flex items-center justify-center mr-4">
            <span className="text-white text-xl">➕</span>
          </div>
          <div>
            <h2 className="text-2xl font-bold text-gray-900">
              {editingId ? 'Modifier' : 'Ajouter'} un Enseignant
            </h2>
            <p className="text-gray-600">
              {editingId ? 'Mettez à jour les informations de l\'enseignant' : 'Créez un nouveau profil enseignant'}
            </p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Nom</label>
              <input
                type="text"
                placeholder="Entrez le nom"
                value={formData.nom}
                onChange={(e) => setFormData({ ...formData, nom: e.target.value })}
                className="form-input"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Prénom</label>
              <input
                type="text"
                placeholder="Entrez le prénom"
                value={formData.prenom}
                onChange={(e) => setFormData({ ...formData, prenom: e.target.value })}
                className="form-input"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Email</label>
              <input
                type="email"
                placeholder="Entrez l'email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                className="form-input"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Grade</label>
              <input
                type="text"
                placeholder="Entrez le grade"
                value={formData.grade}
                onChange={(e) => setFormData({ ...formData, grade: e.target.value })}
                className="form-input"
                required
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Charge d'enseignement</label>
              <input
                type="number"
                placeholder="Entrez la charge"
                value={formData.chargeEnseignement}
                onChange={(e) => setFormData({ ...formData, chargeEnseignement: parseInt(e.target.value) })}
                className="form-input"
                min="0"
                required
              />
            </div>
          </div>
          <div className="flex space-x-4">
            <button type="submit" className="btn-primary">
              {editingId ? 'Modifier l\'enseignant' : 'Ajouter l\'enseignant'}
            </button>
            {editingId && (
              <button
                type="button"
                onClick={() => {
                  setEditingId(null)
                  setFormData({ nom: '', prenom: '', email: '', grade: '', chargeEnseignement: 0 })
                }}
                className="btn-secondary"
              >
                Annuler
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <div className="flex justify-between items-center mb-6">
          <div className="flex items-center">
            <div className="w-12 h-12 bg-emerald-700 rounded-xl flex items-center justify-center mr-4">
              <span className="text-white text-xl">📋</span>
            </div>
            <div>
              <h2 className="text-2xl font-bold text-gray-900">Liste des Enseignants</h2>
              <p className="text-gray-600">{enseignants.length} enseignant{enseignants.length !== 1 ? 's' : ''} enregistré{enseignants.length !== 1 ? 's' : ''}</p>
            </div>
          </div>
          <button
            onClick={handleDownloadPdf}
            className="btn-primary flex items-center space-x-2"
          >
            <span>📄</span>
            <span>Télécharger PDF</span>
          </button>
        </div>

        <div className="overflow-x-auto">
          <table className="table">
            <thead>
              <tr>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Email</th>
                <th>Grade</th>
                <th>Charge d'enseignement</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {enseignants.map((enseignant) => (
                <tr key={enseignant.id} className="hover:bg-slate-50">
                  <td className="font-semibold text-gray-900">{enseignant.nom}</td>
                  <td className="font-medium">{enseignant.prenom}</td>
                  <td className="text-blue-600">{enseignant.email || 'N/A'}</td>
                  <td>
                    <span className="px-3 py-1 bg-slate-100 text-slate-800 rounded-full text-sm font-medium">
                      {enseignant.grade}
                    </span>
                  </td>
                  <td className="font-mono">{enseignant.chargeEnseignement}h</td>
                  <td>
                    <div className="flex space-x-2">
                      <button
                        onClick={() => handleEdit(enseignant)}
                        className="px-3 py-1 bg-amber-700 hover:bg-amber-800 text-white text-sm rounded-lg shadow-md transition-all duration-200"
                      >
                        ✏️ Modifier
                      </button>
                      <button
                        onClick={() => handleDelete(enseignant.id)}
                        className="btn-danger text-sm"
                      >
                        🗑️ Supprimer
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default Enseignants