import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createEpreuve, updateEpreuve, deleteEpreuve } from '../store/slices/epreuvesSlice'

const Epreuves = () => {
  const dispatch = useDispatch()
  const epreuves = useSelector((state) => state.epreuves.list)
  const matieres = useSelector((state) => state.matieres.list)
  const seances = useSelector((state) => state.seances.list)
  const [formData, setFormData] = useState({ nom: '', classe: '', filiere: '', paquets: 1, matiereId: '', seanceId: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    const epreuveData = {
      ...formData,
      paquets: parseInt(formData.paquets, 10) || 1,
      matiere: { id: parseInt(formData.matiereId) },
      seanceExamen: { id: parseInt(formData.seanceId) }
    }
    if (editingId) {
      dispatch(updateEpreuve({ id: editingId, epreuve: epreuveData }))
      setEditingId(null)
    } else {
      dispatch(createEpreuve(epreuveData))
    }
    setFormData({ nom: '', classe: '', filiere: '', paquets: 1, matiereId: '', seanceId: '' })
  }

  const handleEdit = (epreuve) => {
    setFormData({
      nom: epreuve.nom,
      classe: epreuve.classe,
      filiere: epreuve.filiere || '',
      paquets: epreuve.paquets || 1,
      matiereId: epreuve.matiere?.id || '',
      seanceId: epreuve.seanceExamen?.id || ''
    })
    setEditingId(epreuve.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteEpreuve(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Épreuves</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} une Épreuve</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <input
            type="text"
            placeholder="Nom"
            value={formData.nom}
            onChange={(e) => setFormData({ ...formData, nom: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <input
            type="text"
            placeholder="Classe"
            value={formData.classe}
            onChange={(e) => setFormData({ ...formData, classe: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <input
            type="text"
            placeholder="Filière"
            value={formData.filiere}
            onChange={(e) => setFormData({ ...formData, filiere: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <input
            type="number"
            min="1"
            placeholder="Nombre de paquets"
            value={formData.paquets}
            onChange={(e) => setFormData({ ...formData, paquets: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <select
            value={formData.matiereId}
            onChange={(e) => setFormData({ ...formData, matiereId: e.target.value })}
            className="border p-2 rounded"
            required
          >
            <option value="">Sélectionner une matière</option>
            {matieres.map((matiere) => (
              <option key={matiere.id} value={matiere.id}>
                {matiere.nom}
              </option>
            ))}
          </select>
          <select
            value={formData.seanceId}
            onChange={(e) => setFormData({ ...formData, seanceId: e.target.value })}
            className="border p-2 rounded"
            required
          >
            <option value="">Sélectionner une séance</option>
            {seances.map((seance) => (
              <option key={seance.id} value={seance.id}>
                {seance.dateHeure}
              </option>
            ))}
          </select>
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Épreuves</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Nom</th>
              <th className="px-4 py-2">Classe</th>
              <th className="px-4 py-2">Filière</th>
              <th className="px-4 py-2">Matière</th>
              <th className="px-4 py-2">Paquets</th>
              <th className="px-4 py-2">Séance</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {epreuves.map((epreuve) => (
              <tr key={epreuve.id} className="border-b">
                <td className="px-4 py-2">{epreuve.nom}</td>
                <td className="px-4 py-2">{epreuve.classe}</td>
                <td className="px-4 py-2">{epreuve.filiere}</td>
                <td className="px-4 py-2">{epreuve.matiere?.nom}</td>
                <td className="px-4 py-2">{epreuve.paquets}</td>
                <td className="px-4 py-2">{epreuve.seanceExamen?.dateHeure}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(epreuve)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(epreuve.id)}
                    className="bg-red-500 text-white px-2 py-1 rounded hover:bg-red-600"
                  >
                    Supprimer
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default Epreuves