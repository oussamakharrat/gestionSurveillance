import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createCalendrier, updateCalendrier, deleteCalendrier } from '../store/slices/calendriersSlice'

const Calendriers = () => {
  const dispatch = useDispatch()
  const calendriers = useSelector((state) => state.calendriers.list)
  const responsables = useSelector((state) => state.responsables.list)
  const [formData, setFormData] = useState({ nom: '', anneeScolaire: '', responsableId: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    const calendrierData = {
      ...formData,
      responsableSE: { id: parseInt(formData.responsableId) }
    }
    if (editingId) {
      dispatch(updateCalendrier({ id: editingId, calendrier: calendrierData }))
      setEditingId(null)
    } else {
      dispatch(createCalendrier(calendrierData))
    }
    setFormData({ nom: '', anneeScolaire: '', responsableId: '' })
  }

  const handleEdit = (calendrier) => {
    setFormData({
      nom: calendrier.nom,
      anneeScolaire: calendrier.anneeScolaire,
      responsableId: calendrier.responsableSE?.id || ''
    })
    setEditingId(calendrier.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteCalendrier(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Calendriers d'Examen</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} un Calendrier</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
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
            placeholder="Année scolaire"
            value={formData.anneeScolaire}
            onChange={(e) => setFormData({ ...formData, anneeScolaire: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <select
            value={formData.responsableId}
            onChange={(e) => setFormData({ ...formData, responsableId: e.target.value })}
            className="border p-2 rounded"
            required
          >
            <option value="">Sélectionner un responsable</option>
            {responsables.map((responsable) => (
              <option key={responsable.id} value={responsable.id}>
                {responsable.nom} {responsable.prenom}
              </option>
            ))}
          </select>
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Calendriers</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Nom</th>
              <th className="px-4 py-2">Année Scolaire</th>
              <th className="px-4 py-2">Responsable</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {calendriers.map((calendrier) => (
              <tr key={calendrier.id} className="border-b">
                <td className="px-4 py-2">{calendrier.nom}</td>
                <td className="px-4 py-2">{calendrier.anneeScolaire}</td>
                <td className="px-4 py-2">{calendrier.responsableSE?.nom} {calendrier.responsableSE?.prenom}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(calendrier)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(calendrier.id)}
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

export default Calendriers