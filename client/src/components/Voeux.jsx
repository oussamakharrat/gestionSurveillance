import { useState, useEffect } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { useAuth } from '../contexts/AuthContext'
import { fetchVoeux, createVoeu, updateVoeu, deleteVoeu } from '../store/slices/voeuxSlice'
import { fetchAvailableSeances } from '../store/slices/seancesSlice'
import { fetchProfessorInfo } from '../store/slices/professorSlice'
import authService from '../services/authService'
import axios from 'axios'
import { DndContext, closestCenter, KeyboardSensor, PointerSensor, useSensor, useSensors } from '@dnd-kit/core'
import { arrayMove, SortableContext, sortableKeyboardCoordinates, verticalListSortingStrategy } from '@dnd-kit/sortable'
import { useSortable } from '@dnd-kit/sortable'
import { CSS } from '@dnd-kit/utilities'

const getSeanceLabel = (seance) => {
  if (!seance) return 'Séance'
  if (seance.epreuves && seance.epreuves.length > 0) {
    return seance.epreuves.map(e => e.matiere?.nom || e.nom).join(', ')
  }
  return seance.id ? `Séance #${seance.id}` : 'Séance'
}

const DraggableSeance = ({ seance, formatDate, getTimeSlot }) => {
  const { attributes, listeners, setNodeRef, transform, transition } = useSortable({ id: seance.id })

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
  }

  return (
    <div
      ref={setNodeRef}
      style={style}
      {...attributes}
      {...listeners}
      className="bg-white p-3 rounded-lg shadow-sm border cursor-grab active:cursor-grabbing hover:shadow-md transition-shadow"
    >
      <div className="font-medium">{getSeanceLabel(seance)}</div>
      <div className="text-sm text-gray-600">
        {formatDate(seance.dateHeure)}
      </div>
      <div className="text-xs text-blue-600">
        {getTimeSlot(seance.dateHeure)}
      </div>
      <div className="text-xs text-gray-500">
        {seance.surveillantsRequis} surveillant(s) requis
      </div>
    </div>
  )
}

const Voeux = () => {
  const { userRole, currentUser } = useAuth()
  const dispatch = useDispatch()
  const voeux = useSelector((state) => state.voeux.list)
  const voeuxStatus = useSelector((state) => state.voeux.status)
  const voeuxError = useSelector((state) => state.voeux.error)
  const seances = useSelector((state) => state.seances.list)
  const chargeSurveillance = useSelector((state) => state.professor.chargeSurveillance)
  const chargeEnseignement = useSelector((state) => state.professor.chargeEnseignement)
  const voeuxActifs = useSelector((state) => state.professor.voeuxActifs)
  const [formData, setFormData] = useState({ priorite: 1, seanceId: '' })
  const [editingId, setEditingId] = useState(null)

  const sensors = useSensors(
    useSensor(PointerSensor),
    useSensor(KeyboardSensor, {
      coordinateGetter: sortableKeyboardCoordinates,
    })
  )

  const handlePreviewPDF = async () => {
    try {
      const response = await axios.get(`${authService.getApiBaseUrl()}/voeux/pdf`, {
        responseType: 'blob',
        headers: {
          ...authService.getAuthHeaders(),
          Accept: 'application/pdf'
        }
      })
      const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }))
      const link = document.createElement('a')
      link.href = url
      link.target = '_blank'
      link.download = 'voeux_preview.pdf'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
    } catch (error) {
      alert('Impossible de générer le PDF des vœux')
    }
  }

  const handleDragEnd = (event) => {
    const { active, over } = event
    if (over && over.id === 'selected-session') {
      setFormData({ ...formData, seanceId: active.id })
    }
  }

  useEffect(() => {
    dispatch(fetchVoeux())
    dispatch(fetchAvailableSeances()) // Fetch only available séances
    dispatch(fetchProfessorInfo()) // Fetch professor info with charge
  }, [dispatch])

  const handleSubmit = async (e) => {
    e.preventDefault()
    const action = editingId ? 'modifier' : 'ajouter'
    if (!window.confirm(`Êtes-vous sûr de vouloir ${action} ce vœu ?`)) {
      return
    }
    const voeuData = {
      priorite: parseInt(formData.priorite),
      seanceExamen: { id: parseInt(formData.seanceId) }
    }
    try {
      if (editingId) {
        await dispatch(updateVoeu({ id: editingId, voeu: voeuData }))
        setEditingId(null)
      } else {
        await dispatch(createVoeu(voeuData))
      }
      setFormData({ priorite: 1, seanceId: '' })
      // Refresh the list and available séances after create/update
      dispatch(fetchVoeux())
      dispatch(fetchAvailableSeances())
      dispatch(fetchProfessorInfo())
    } catch (error) {
      console.error('Error creating/updating voeu:', error)
    }
  }

  const handleEdit = (voeu) => {
    setFormData({
      priorite: voeu.priorite,
      seanceId: voeu.seanceExamen?.id || ''
    })
    setEditingId(voeu.id)
  }

  const handleDelete = async (id) => {
    if (window.confirm('Êtes-vous sûr de vouloir supprimer ce vœu ?')) {
      try {
        await dispatch(deleteVoeu(id))
        dispatch(fetchVoeux())
        dispatch(fetchAvailableSeances()) // Refresh available séances after deletion
        dispatch(fetchProfessorInfo())
      } catch (error) {
        console.error('Error deleting voeu:', error)
      }
    }
  }

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A'
    try {
      const date = new Date(dateString)
      return date.toLocaleString('fr-FR', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    } catch {
      return 'Date invalide'
    }
  }

  const getTimeSlot = (dateString) => {
    if (!dateString) return 'N/A'
    try {
      const date = new Date(dateString)
      const hour = date.getHours()
      const minute = date.getMinutes()

      if (hour === 8 && minute === 30) return '8h30 - 10h30'
      if (hour === 11 && minute === 30) return '11h30 - 13h30'
      if (hour === 14 && minute === 30) return '14h30 - 16h30'
      return `${hour}h${minute.toString().padStart(2, '0')}`
    } catch {
      return 'N/A'
    }
  }

  const limitReached = chargeSurveillance > 0 && voeuxActifs >= chargeSurveillance

  const filteredVoeux = currentUser
    ? voeux.filter((voeu) => voeu.enseignant?.email === currentUser.email)
    : voeux

  return (
    <div className="space-y-8">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-gray-800">Gestion des Vœux</h1>
        {chargeSurveillance > 0 && (
          <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
            <div className="text-sm text-gray-600">Charge de surveillance</div>
            <div className="text-2xl font-bold text-blue-700">{chargeSurveillance} séance(s)</div>
            <div className="text-xs text-gray-500 mt-1">
              Charge d'enseignement: {chargeEnseignement} × 1.5
            </div>
            <div className="text-xs text-gray-500 mt-1">
              Vœux saisis: {voeuxActifs} / {chargeSurveillance}
            </div>
          </div>
        )}
      </div>

      {voeuxError && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
          Erreur: {typeof voeuxError === 'string' ? voeuxError : JSON.stringify(voeuxError)}
        </div>
      )}

      {userRole === 'PROFESSOR' && (
        <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
          <h2 className="text-xl font-semibold mb-4">{editingId ? 'Modifier' : 'Ajouter'} un Vœu</h2>
          {limitReached && (
            <div className="mb-4 rounded-md border border-amber-300 bg-amber-50 px-4 py-3 text-sm text-amber-800">
              Vous avez atteint votre charge de surveillance. Supprimez un vœu existant pour en ajouter un nouveau.
            </div>
          )}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <DndContext sensors={sensors} onDragEnd={handleDragEnd}>
              <div>
                <h3 className="text-sm font-medium mb-2">Séances disponibles (glissez-déposez vers la zone sélectionnée)</h3>
                <div className="grid grid-cols-1 gap-2 max-h-60 overflow-y-auto">
                  <SortableContext items={seances.map(s => s.id)} strategy={verticalListSortingStrategy}>
                    {seances.map((seance) => (
                      <DraggableSeance
                        key={seance.id}
                        seance={seance}
                        formatDate={formatDate}
                        getTimeSlot={getTimeSlot}
                      />
                    ))}
                  </SortableContext>
                </div>
              </div>
              <div>
                <h3 className="text-sm font-medium mb-2">Séance sélectionnée</h3>
                <div
                  id="selected-session"
                  className="min-h-[100px] border-2 border-dashed border-gray-300 rounded-lg p-4 flex items-center justify-center"
                >
                  {formData.seanceId ? (
                    (() => {
                      const selectedSeance = seances.find(s => s.id.toString() === formData.seanceId)
                      return selectedSeance ? (
                        <div className="text-center">
                          <div className="font-medium">
                            {getSeanceLabel(selectedSeance)}
                          </div>
                          <div className="text-sm text-gray-600">
                            {formatDate(selectedSeance.dateHeure)}
                          </div>
                          <div className="text-xs text-blue-600">
                            {getTimeSlot(selectedSeance.dateHeure)}
                          </div>
                        </div>
                      ) : 'Séance non trouvée'
                    })()
                  ) : (
                    <span className="text-gray-500">Glissez une séance ici</span>
                  )}
                </div>
              </div>
            </DndContext>
            <select
              value={formData.priorite}
              onChange={(e) => setFormData({ ...formData, priorite: parseInt(e.target.value) })}
              className="border p-2 rounded"
              required
              disabled={voeuxStatus === 'loading'}
            >
              <option value={1}>Haute priorité</option>
              <option value={2}>Moyenne priorité</option>
              <option value={3}>Basse priorité</option>
            </select>
          </div>
          <div className="flex gap-2 mt-4">
            <button
              type="submit"
              className="bg-slate-700 text-white px-4 py-2 rounded hover:bg-slate-800 disabled:opacity-50 disabled:cursor-not-allowed"
              disabled={voeuxStatus === 'loading' || limitReached}
            >
              {limitReached ? 'Limite atteinte' : voeuxStatus === 'loading' ? 'Chargement...' : (editingId ? 'Modifier' : 'Ajouter')}
            </button>
            <button
              type="button"
              onClick={handlePreviewPDF}
              className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
              disabled={voeuxStatus === 'loading'}
            >
              Aperçu PDF
            </button>
            {editingId && (
              <button
                type="button"
                onClick={() => {
                  setEditingId(null)
                  setFormData({ priorite: 1, seanceId: '' })
                }}
                className="bg-gray-500 text-white px-4 py-2 rounded hover:bg-gray-600"
                disabled={voeuxStatus === 'loading'}
              >
                Annuler
              </button>
            )}
          </div>
        </form>
      )}

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Liste des Vœux</h2>
        {voeuxStatus === 'loading' ? (
          <p className="text-gray-500 text-center py-8">Chargement des vœux...</p>
        ) : filteredVoeux.length === 0 ? (
          <p className="text-gray-500 text-center py-8">Aucun vœu trouvé. Créez votre premier vœu ci-dessus.</p>
        ) : (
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
              {filteredVoeux.map((voeu) => (
                <tr key={voeu.id} className="border-b hover:bg-gray-50">
                  <td className="px-4 py-2">
                    {voeu.enseignant && voeu.enseignant.nom && voeu.enseignant.prenom
                      ? `${voeu.enseignant.nom} ${voeu.enseignant.prenom}`
                      : voeu.enseignant?.nom || voeu.enseignant?.prenom || 'N/A'}
                  </td>
                  <td className="px-4 py-2">
                    {voeu.seanceExamen ? (
                      <>
                        <div className="font-medium">
                          {getSeanceLabel(voeu.seanceExamen)}
                        </div>
                        {voeu.seanceExamen.dateHeure && (
                          <>
                            <div className="text-sm text-gray-500">
                              {formatDate(voeu.seanceExamen.dateHeure)}
                            </div>
                            <div className="text-xs text-blue-600 font-medium">
                              {getTimeSlot(voeu.seanceExamen.dateHeure)}
                            </div>
                          </>
                        )}
                        {voeu.seanceExamen.surveillantsRequis && (
                          <div className="text-xs text-gray-400">
                            {voeu.seanceExamen.surveillantsRequis} surveillant(s) requis
                          </div>
                        )}
                      </>
                    ) : 'N/A'}
                  </td>
                  <td className="px-4 py-2">
                    <span className={`px-2 py-1 rounded text-sm ${voeu.priorite === 1 ? 'bg-green-100 text-green-800' :
                        voeu.priorite === 2 ? 'bg-yellow-100 text-yellow-800' :
                          'bg-red-100 text-red-800'
                      }`}>
                      {voeu.priorite === 1 ? 'Haute priorité' :
                        voeu.priorite === 2 ? 'Moyenne priorité' :
                          'Basse priorité'}
                    </span>
                  </td>
                  <td className="px-4 py-2">
                    <span className={`px-2 py-1 rounded text-sm inline-block mb-2 ${voeu.status === 'APPROVED' ? 'bg-green-100 text-green-800' :
                        voeu.status === 'REJECTED' ? 'bg-red-100 text-red-800' :
                          'bg-yellow-100 text-yellow-800'
                      }`}>
                      {voeu.status === 'APPROVED' ? 'Approuvé' :
                        voeu.status === 'REJECTED' ? 'Rejeté' :
                          'En attente'}
                    </span>
                    {userRole === 'PROFESSOR' && (
                      <div className="flex gap-2">
                        <button
                          onClick={() => handleEdit(voeu)}
                          className="bg-amber-700 text-white px-2 py-1 rounded text-sm hover:bg-amber-800"
                          disabled={voeuxStatus === 'loading'}
                        >
                          Modifier
                        </button>
                        <button
                          onClick={() => handleDelete(voeu.id)}
                          className="bg-red-500 text-white px-2 py-1 rounded text-sm hover:bg-red-600"
                          disabled={voeuxStatus === 'loading'}
                        >
                          Supprimer
                        </button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}

export default Voeux