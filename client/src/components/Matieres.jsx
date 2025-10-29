import { useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { createMatiere, updateMatiere, deleteMatiere } from '../store/slices/matieresSlice'

const Matieres = () => {
  const dispatch = useDispatch()
  const matieres = useSelector((state) => state.matieres.list)
  const [formData, setFormData] = useState({ nom: '', code: '' })
  const [editingId, setEditingId] = useState(null)

  const handleSubmit = (e) => {
    e.preventDefault()
    if (editingId) {
      dispatch(updateMatiere({ id: editingId, matiere: formData }))
      setEditingId(null)
    } else {
      dispatch(createMatiere(formData))
    }
    setFormData({ nom: '', code: '' })
  }

  const handleEdit = (matiere) => {
    setFormData(matiere)
    setEditingId(matiere.id)
  }

  const handleDelete = (id) => {
    dispatch(deleteMatiere(id))
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Gestion des Matières</h1>

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} une Matière</h2>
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
            placeholder="Code"
            value={formData.code}
            onChange={(e) => setFormData({ ...formData, code: e.target.value })}
            className="border p-2 rounded"
            required
          />
        </div>
        <button type="submit" className="mt-4 bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800">
          {editingId ? 'Modifier' : 'Ajouter'}
        </button>
      </form>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Matières</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Nom</th>
              <th className="px-4 py-2">Code</th>
              <th className="px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {matieres.map((matiere) => (
              <tr key={matiere.id} className="border-b">
                <td className="px-4 py-2">{matiere.nom}</td>
                <td className="px-4 py-2">{matiere.code}</td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleEdit(matiere)}
                    className="bg-amber-700 text-white px-2 py-1 rounded mr-2 hover:bg-amber-800"
                  >
                    Modifier
                  </button>
                  <button
                    onClick={() => handleDelete(matiere.id)}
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

export default Matieres