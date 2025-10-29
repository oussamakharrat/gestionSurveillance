import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createSeance, updateSeance, deleteSeance } from '../store/slices/seancesSlice'

const Seances = () => {
  const dispatch = useDispatch()
  const seances = useSelector((state) => state.seances.list)
  const calendriers = useSelector((state) => state.calendriers.list)
  const [formData, setFormData] = useState({ dateHeure: '', surveillantsRequis: 1, calendrierId: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    const seanceData = {
      ...formData,
      surveillantsRequis: parseInt(formData.surveillantsRequis),
      calendrierExamen: { id: parseInt(formData.calendrierId) }
    }
    if (editingId) {
      dispatch(updateSeance({ id: editingId, seance: seanceData }))
      setEditingId(null)
    } else {
      dispatch(createSeance(seanceData))
    }
    setFormData({ dateHeure: '', surveillantsRequis: 1, calendrierId: '' })
  }

  const handleEdit = (seance) => {
    setFormData({
      dateHeure: seance.dateHeure,
      surveillantsRequis: seance.surveillantsRequis,
      calendrierId: seance.calendrierExamen?.id || ''
    })
    setEditingId(seance.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteSeance(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Séances d'Examen</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} une Séance</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <input
            type="datetime-local"
            placeholder="Date et heure"
            value={formData.dateHeure}
            onChange={(e) => setFormData({ ...formData, dateHeure: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <input
            type="number"
            placeholder="Surveillants requis"
            value={formData.surveillantsRequis}
            onChange={(e) => setFormData({ ...formData, surveillantsRequis: parseInt(e.target.value) })}
            className="border p-2 rounded"
            min="1"
            required
          />
          <select
            value={formData.calendrierId}
            onChange={(e) => setFormData({ ...formData, calendrierId: e.target.value })}
            className="border p-2 rounded"
            required
          >
            <option value="">Sélectionner un calendrier</option>
            {calendriers.map((calendrier) => (
              <option key={calendrier.id} value={calendrier.id}>
                {calendrier.nom} - {calendrier.anneeScolaire}
              </option>
            ))}
          </select>
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Séances</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Date et Heure</th>
              <th className="px-4 py-2">Surveillants Requis</th>
              <th className="px-4 py-2">Calendrier</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {seances.map((seance) => (
              <tr key={seance.id} className="border-b">
                <td className="px-4 py-2">{new Date(seance.dateHeure).toLocaleString()}</td>
                <td className="px-4 py-2">{seance.surveillantsRequis}</td>
                <td className="px-4 py-2">{seance.calendrierExamen?.nom}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(seance)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(seance.id)}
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

export default Seances