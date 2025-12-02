import { useEffect, useMemo, useState } from 'react'
import { useSelector, useDispatch } from 'react-redux'
import { fetchVoeux, createVoeu, deleteVoeu, approveVoeu } from '../store/slices/voeuxSlice'
import { fetchAvailableSeances } from '../store/slices/seancesSlice'
import { fetchProfessorInfo } from '../store/slices/professorSlice'
import { useAuth } from '../contexts/AuthContext'
import axios from 'axios'

const WEEK_DAYS = [
  { label: 'Lundi', value: 1 },
  { label: 'Mardi', value: 2 },
  { label: 'Mercredi', value: 3 },
  { label: 'Jeudi', value: 4 },
  { label: 'Vendredi', value: 5 },
  { label: 'Samedi', value: 6 }
]

const VoeuxTimetable = () => {
  const dispatch = useDispatch()
  const { currentUser } = useAuth()
  const voeux = useSelector((state) => state.voeux.list)
  const seances = useSelector((state) => state.seances.list)
  const voeuxStatus = useSelector((state) => state.voeux.status)
  const seancesStatus = useSelector((state) => state.seances.status)
  const chargeSurveillance = useSelector((state) => state.professor.chargeSurveillance)
  const voeuxActifs = useSelector((state) => state.professor.voeuxActifs)
  const [prioritySelections, setPrioritySelections] = useState({})

  useEffect(() => {
    dispatch(fetchVoeux())
    dispatch(fetchAvailableSeances())
    dispatch(fetchProfessorInfo())
  }, [dispatch])

  const formatDateTime = (dateTimeString) => {
    const date = new Date(dateTimeString)
    return date.toLocaleDateString('fr-FR', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  const getPriorityColor = (priorite) => {
    switch (priorite) {
      case 1: return 'bg-green-100 text-green-800 border-l-4 border-green-500'
      case 2: return 'bg-yellow-100 text-yellow-800 border-l-4 border-yellow-500'
      case 3: return 'bg-red-100 text-red-800 border-l-4 border-red-500'
      default: return 'bg-gray-100 text-gray-800 border-l-4 border-gray-500'
    }
  }

  const getPriorityLabel = (priorite) => {
    switch (priorite) {
      case 1: return 'Haute priorité'
      case 2: return 'Moyenne priorité'
      case 3: return 'Basse priorité'
      default: return 'Non défini'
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

  const getSeanceLabel = (seance) => {
    if (!seance) return 'Séance'
    if (seance.epreuves && seance.epreuves.length > 0) {
      return seance.epreuves.map(e => e.matiere?.nom || e.nom).join(', ')
    }
    return seance.id ? `Séance #${seance.id}` : 'Séance'
  }

  const getStatusLabel = (status) => {
    switch (status) {
      case 'APPROVED':
        return { label: 'Approuvé', classes: 'bg-green-100 text-green-800' }
      case 'REJECTED':
        return { label: 'Rejeté', classes: 'bg-red-100 text-red-800' }
      default:
        return { label: 'En attente', classes: 'bg-yellow-100 text-yellow-800' }
    }
  }

  const myVoeux = currentUser
    ? voeux.filter((voeu) => voeu.enseignant?.email === currentUser.email)
    : voeux

  const handlePriorityChange = (seanceId, value) => {
    setPrioritySelections((prev) => ({
      ...prev,
      [seanceId]: parseInt(value, 10)
    }))
  }

  const handleChoose = async (seanceId) => {
    const limitReached = chargeSurveillance > 0 && voeuxActifs >= chargeSurveillance
    if (limitReached) {
      alert('Vous avez atteint votre charge de surveillance.')
      return
    }
    const priorite = prioritySelections[seanceId] || 1
    try {
      await dispatch(createVoeu({
        priorite,
        seanceExamen: { id: seanceId }
      })).unwrap()
      dispatch(fetchVoeux())
      dispatch(fetchAvailableSeances())
      dispatch(fetchProfessorInfo())
    } catch (error) {
      alert(typeof error === 'string' ? error : 'Impossible de sélectionner cette séance')
    }
  }

  const handleRelease = async (id) => {
    if (!window.confirm('Supprimer ce vœu ?')) return
    await dispatch(deleteVoeu(id))
    dispatch(fetchVoeux())
    dispatch(fetchAvailableSeances())
    dispatch(fetchProfessorInfo())
  }

  const handleApprove = async (id) => {
    if (!window.confirm('Valider ce vœu ?')) return
    try {
      await dispatch(approveVoeu(id)).unwrap()
      dispatch(fetchVoeux())
      dispatch(fetchProfessorInfo())
    } catch (error) {
      alert(typeof error === 'string' ? error : 'Impossible de valider ce vœu')
    }
  }

  const handleExportPdf = async () => {
    try {
      const response = await axios.get('http://localhost:8080/api/voeux/pdf', {
        responseType: 'blob',
        headers: {
          Authorization: `Bearer ${localStorage.getItem('token')}`
        }
      })
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', 'mes_voeux.pdf')
      document.body.appendChild(link)
      link.click()
      link.remove()
    } catch (error) {
      console.error('Error downloading PDF:', error)
      alert('Erreur lors du téléchargement du PDF')
    }
  }

  const isLoading = voeuxStatus === 'loading' || seancesStatus === 'loading'

  const timetable = useMemo(() => {
    const slotMap = new Map()
    const grid = WEEK_DAYS.reduce((acc, day) => {
      acc[day.value] = {}
      return acc
    }, {})

    seances.forEach((seance) => {
      if (!seance?.dateHeure) return
      const date = new Date(seance.dateHeure)
      if (Number.isNaN(date.getTime())) return

      const rawDay = date.getDay()
      const normalizedDay = rawDay === 0 ? 7 : rawDay
      if (normalizedDay < 1 || normalizedDay > 6) return

      const minutes = date.getHours() * 60 + date.getMinutes()
      const slotKey = `${date.getHours()}-${date.getMinutes()}`
      const slotLabel = getTimeSlot(seance.dateHeure)

      if (!slotMap.has(slotKey)) {
        slotMap.set(slotKey, { key: slotKey, label: slotLabel, minutes })
      }

      if (!grid[normalizedDay][slotKey]) {
        grid[normalizedDay][slotKey] = []
      }
      grid[normalizedDay][slotKey].push(seance)
    })

    const slots = Array.from(slotMap.values()).sort((a, b) => a.minutes - b.minutes)
    return { grid, slots }
  }, [seances])

  if (isLoading) {
    return (
      <div className="flex min-h-[60vh] items-center justify-center">
        <div className="text-slate-500">Chargement...</div>
      </div>
    )
  }

  const allWishesApproved = myVoeux.length > 0 && myVoeux.every(v => v.status === 'APPROVED')

  return (
    <div className="space-y-10">
      <section className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <div className="px-6 py-8 sm:px-8">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <p className="text-sm font-medium text-indigo-600">Emploi du temps</p>
              <h1 className="mt-2 text-3xl font-semibold text-slate-900">Gestion des vœux</h1>
              <p className="mt-1 text-sm text-slate-500">
                Sélectionnez vos créneaux de surveillance directement depuis la liste des séances disponibles.
              </p>
            </div>
            <dl className="grid grid-cols-1 gap-4 sm:grid-cols-3">
              {[
                { label: 'Charge requise', value: `${chargeSurveillance ?? 0}` },
                { label: 'Vœux actifs', value: `${voeuxActifs ?? 0}` },
                { label: 'Séances libres', value: seances.length }
              ].map((item) => (
                <div key={item.label} className="rounded-lg bg-slate-50 px-4 py-3 text-center">
                  <dt className="text-xs font-medium text-slate-500">{item.label}</dt>
                  <dd className="text-lg font-semibold text-slate-900">{item.value}</dd>
                </div>
              ))}
            </dl>
          </div>
        </div>
      </section>

      <section className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <div className="px-6 py-4 sm:flex sm:items-center sm:justify-between">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">Séances (lundi à samedi)</h2>
            <p className="text-sm text-slate-500">Visualisez les créneaux dans un emploi du temps et sélectionnez votre priorité.</p>
          </div>
          <p className="mt-2 text-sm text-slate-500 sm:mt-0">{seances.length} créneau(x) proposé(s)</p>
        </div>
        <div className="overflow-x-auto">
          {timetable.slots.length === 0 ? (
            <div className="px-6 py-6 text-center text-slate-500">
              Aucune séance n'est disponible pour le moment.
            </div>
          ) : (
            <table className="min-w-full border-t border-slate-200 text-sm">
              <thead>
                <tr className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                  <th className="px-4 py-3 text-left">Jour</th>
                  {timetable.slots.map((slot) => (
                    <th key={slot.key} className="px-4 py-3 text-center">{slot.label}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {WEEK_DAYS.map((day) => (
                  <tr key={day.value} className="border-t border-slate-100">
                    <th scope="row" className="bg-slate-50 px-4 py-4 text-left text-slate-600">{day.label}</th>
                    {timetable.slots.map((slot) => {
                      const cellSeances = timetable.grid[day.value]?.[slot.key] || []
                      return (
                        <td key={slot.key} className="align-top px-3 py-4">
                          {cellSeances.length === 0 ? (
                            <span className="text-xs text-slate-300">—</span>
                          ) : (
                            <div className="space-y-3">
                              {cellSeances.map((seance) => (
                                <div key={seance.id} className="rounded-xl border border-slate-200 p-3 shadow-sm">
                                  <p className="text-sm font-semibold text-slate-900">{getSeanceLabel(seance)}</p>
                                  <p className="text-xs text-slate-500">{formatDateTime(seance.dateHeure)}</p>
                                  <div className="mt-3 flex items-center gap-2">
                                    <label htmlFor={`priority-${seance.id}`} className="text-xs text-slate-500">
                                      Priorité
                                    </label>
                                    <select
                                      id={`priority-${seance.id}`}
                                      value={prioritySelections[seance.id] || 1}
                                      onChange={(e) => handlePriorityChange(seance.id, e.target.value)}
                                      className="rounded-md border-slate-300 text-xs shadow-sm focus:border-indigo-500 focus:ring-indigo-500"
                                    >
                                      <option value={1}>Haute</option>
                                      <option value={2}>Moyenne</option>
                                      <option value={3}>Basse</option>
                                    </select>
                                  </div>
                                  <button
                                    onClick={() => handleChoose(seance.id)}
                                    disabled={chargeSurveillance > 0 && voeuxActifs >= chargeSurveillance}
                                    className={`mt-3 inline-flex w-full justify-center rounded-md px-2 py-1.5 text-xs font-semibold text-white shadow-sm focus:outline-none focus:ring-2 focus:ring-offset-1 ${chargeSurveillance > 0 && voeuxActifs >= chargeSurveillance
                                      ? 'bg-slate-400 cursor-not-allowed'
                                      : 'bg-indigo-600 hover:bg-indigo-500 focus:ring-indigo-500'
                                      }`}
                                  >
                                    {chargeSurveillance > 0 && voeuxActifs >= chargeSurveillance ? 'Limite atteinte' : 'Choisir'}
                                  </button>
                                </div>
                              ))}
                            </div>
                          )}
                        </td>
                      )
                    })}
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </section>

      <section className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <div className="px-6 py-4 sm:flex sm:items-center sm:justify-between">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">Mes vœux</h2>
            <p className="text-sm text-slate-500">Séances déjà sélectionnées. Vous pouvez les libérer à tout moment.</p>
          </div>
          <div className="flex items-center gap-4">
            <p className="mt-2 text-sm text-slate-500 sm:mt-0">{myVoeux.length} vœu(x)</p>
            <div className="relative group">
              <button
                onClick={handleExportPdf}
                disabled={!allWishesApproved}
                className={`inline-flex items-center rounded-md px-3 py-2 text-sm font-semibold text-white shadow-sm focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600 ${allWishesApproved
                    ? 'bg-indigo-600 hover:bg-indigo-500'
                    : 'bg-slate-400 cursor-not-allowed'
                  }`}
              >
                Exporter PDF
              </button>
              {!allWishesApproved && (
                <div className="absolute bottom-full mb-2 left-1/2 -translate-x-1/2 w-48 rounded bg-slate-800 px-2 py-1 text-center text-xs text-white opacity-0 transition-opacity group-hover:opacity-100">
                  Validez tous vos vœux pour exporter
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                {['Séance', 'Date', 'Priorité', 'Statut', 'Actions'].map((header) => (
                  <th
                    key={header}
                    scope="col"
                    className="px-6 py-3 text-left text-xs font-semibold uppercase tracking-wider text-slate-500"
                  >
                    {header}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 bg-white text-sm">
              {myVoeux.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-6 text-center text-slate-500">
                    Aucun vœu pour l'instant.
                  </td>
                </tr>
              )}
              {myVoeux.map((voeu) => (
                <tr key={voeu.id}>
                  <td className="px-6 py-4 font-medium text-slate-900">{getSeanceLabel(voeu.seanceExamen)}</td>
                  <td className="px-6 py-4 text-slate-600">{formatDateTime(voeu.seanceExamen?.dateHeure)}</td>
                  <td className="px-6 py-4">
                    <span className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${getPriorityColor(voeu.priorite)}`}>
                      {getPriorityLabel(voeu.priorite)}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    {(() => {
                      const statusInfo = getStatusLabel(voeu.status)
                      return (
                        <span className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${statusInfo.classes}`}>
                          {statusInfo.label}
                        </span>
                      )
                    })()}
                  </td>
                  <td className="px-6 py-4 text-right space-x-2">
                    {voeu.status !== 'APPROVED' && (
                      <button
                        onClick={() => handleApprove(voeu.id)}
                        className="inline-flex items-center rounded-md bg-green-50 px-3 py-2 text-sm font-medium text-green-700 hover:bg-green-100 ring-1 ring-inset ring-green-600/20"
                      >
                        Valider
                      </button>
                    )}
                    <button
                      onClick={() => handleRelease(voeu.id)}
                      className="inline-flex items-center rounded-md border border-slate-200 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                    >
                      Libérer
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}

export default VoeuxTimetable