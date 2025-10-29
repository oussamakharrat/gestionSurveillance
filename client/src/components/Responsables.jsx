import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createResponsable, updateResponsable, deleteResponsable } from '../store/slices/responsablesSlice'

const Responsables = () => {
  const dispatch = useDispatch()
  const responsables = useSelector((state) => state.responsables.list)
  const [formData, setFormData] = useState({ nom: '', prenom: '', email: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    if (editingId) {
      dispatch(updateResponsable({ id: editingId, responsable: formData }))
      setEditingId(null)
    } else {
      dispatch(createResponsable(formData))
    }
    setFormData({ nom: '', prenom: '', email: '' })
  }

  const handleEdit = (responsable) => {
    setFormData(responsable)
    setEditingId(responsable.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteResponsable(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Responsables SE</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} un Responsable</h2>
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
            placeholder="Prénom"
            value={formData.prenom}
            onChange={(e) => setFormData({ ...formData, prenom: e.target.value })}
            className="border p-2 rounded"
            required
          />
          <input
            type="email"
            placeholder="Email"
            value={formData.email}
            onChange={(e) => setFormData({ ...formData, email: e.target.value })}
            className="border p-2 rounded"
            required
          />
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Responsables</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Nom</th>
              <th className="px-4 py-2">Prénom</th>
              <th className="px-4 py-2">Email</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {responsables.map((responsable) => (
              <tr key={responsable.id} className="border-b">
                <td className="px-4 py-2">{responsable.nom}</td>
                <td className="px-4 py-2">{responsable.prenom}</td>
                <td className="px-4 py-2">{responsable.email}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(responsable)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(responsable.id)}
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

export default Responsables