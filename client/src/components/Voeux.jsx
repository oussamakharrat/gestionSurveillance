import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createVoeu, updateVoeu, deleteVoeu } from '../store/slices/voeuxSlice'

const Voeux = () => {
  const dispatch = useDispatch()
  const voeux = useSelector((state) => state.voeux.list)
  const enseignants = useSelector((state) => state.enseignants.list)
  const seances = useSelector((state) => state.seances.list)
  const [formData, setFormData] = useState({ priorite: 1, enseignantId: '', seanceId: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    const voeuData = {
      ...formData,
      priorite: parseInt(formData.priorite),
      enseignant: { id: parseInt(formData.enseignantId) },
      seanceExamen: { id: parseInt(formData.seanceId) }
    }
    if (editingId) {
      dispatch(updateVoeu({ id: editingId, voeu: voeuData }))
      setEditingId(null)
    } else {
      dispatch(createVoeu(voeuData))
    }
    setFormData({ priorite: 1, enseignantId: '', seanceId: '' })
  }

  const handleEdit = (voeu) => {
    setFormData({
      priorite: voeu.priorite,
      enseignantId: voeu.enseignant?.id || '',
      seanceId: voeu.seanceExamen?.id || ''
    })
    setEditingId(voeu.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteVoeu(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Vœux</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} un Vœu</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <select
            value={formData.enseignantId}
            onChange={(e) => setFormData({ ...formData, enseignantId: e.target.value })}
            className="border p-2 rounded"
            required
          >
            <option value="">Sélectionner un enseignant</option>
            {enseignants.map((enseignant) => (
              <option key={enseignant.id} value={enseignant.id}>
                {enseignant.nom} {enseignant.prenom}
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
          <select
            value={formData.priorite}
            onChange={(e) => setFormData({ ...formData, priorite: parseInt(e.target.value) })}
            className="border p-2 rounded"
            required
          >
            <option value={1}>Priorité 1</option>
            <option value={2}>Priorité 2</option>
            <option value={3}>Priorité 3</option>
          </select>
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Vœux</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Enseignant</th>
              <th className="px-4 py-2">Séance</th>
              <th className="px-4 py-2">Priorité</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {voeux.map((voeu) => (
              <tr key={voeu.id} className="border-b">
                <td className="px-4 py-2">{voeu.enseignant?.nom} {voeu.enseignant?.prenom}</td>
                <td className="px-4 py-2">{new Date(voeu.seanceExamen?.dateHeure).toLocaleString()}</td>
                <td className="px-4 py-2">{voeu.priorite}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(voeu)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(voeu.id)}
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

export default Voeux