import { useEffect } from 'react'
import { useAuth } from '../contexts/AuthContext'
import { useSelector, useDispatch } from 'react-redux'
import { fetchProfessorInfo } from '../store/slices/professorSlice'

const Profile = () => {
  const dispatch = useDispatch()
  const { currentUser } = useAuth()
  const { enseignant, chargeSurveillance, chargeEnseignement, status, error } = useSelector((state) => state.professor)

  useEffect(() => {
    dispatch(fetchProfessorInfo())
  }, [dispatch])

  const initials = enseignant
    ? `${enseignant.prenom?.charAt(0) ?? ''}${enseignant.nom?.charAt(0) ?? ''}`.toUpperCase()
    : 'SE'

  const matieres = enseignant?.matieres ?? []
  const unavailableDays = (enseignant?.joursIndisponibles ?? '')
    .split(',')
    .map((day) => day.trim())
    .filter(Boolean)

  if (status === 'loading') {
    return (
      <div className="flex min-h-[50vh] items-center justify-center rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <p className="text-slate-500">Chargement des informations...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-700">
        Impossible de charger les informations du profil.
      </div>
    )
  }

  return (
    <div className="space-y-8">
      <section className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <div className="flex flex-col gap-6 px-6 py-8 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-full bg-indigo-600 text-2xl font-semibold text-white">
              {initials}
            </div>
            <div>
              <p className="text-sm font-medium text-indigo-600">Profil enseignant</p>
              <h1 className="text-3xl font-semibold text-slate-900">
                {enseignant ? `${enseignant.prenom} ${enseignant.nom}` : 'Enseignant'}
              </h1>
              <p className="text-sm text-slate-500">{currentUser?.email}</p>
            </div>
          </div>
          <dl className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            {[
              { label: 'Grade', value: enseignant?.grade?.grade ?? '—' },
              { label: 'Charge enseignement', value: `${chargeEnseignement ?? 0} séances` },
              { label: 'Charge surveillance', value: `${chargeSurveillance ?? 0} séances` },
            ].map((item) => (
              <div key={item.label} className="rounded-lg bg-slate-50 px-4 py-3 text-center">
                <dt className="text-xs font-medium text-slate-500">{item.label}</dt>
                <dd className="text-lg font-semibold text-slate-900">{item.value}</dd>
              </div>
            ))}
          </dl>
        </div>
      </section>

      <section className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <article className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
          <div className="px-6 py-5 border-b border-slate-100">
            <h2 className="text-base font-semibold text-slate-900">Informations personnelles</h2>
            <p className="text-sm text-slate-500">Coordonnées principales et statut.</p>
          </div>
          <dl className="divide-y divide-slate-100 text-sm">
            {[
              { label: 'Nom complet', value: enseignant ? `${enseignant.nom} ${enseignant.prenom}` : '—' },
              { label: 'Email', value: currentUser?.email ?? '—' },
              { label: 'Téléphone', value: enseignant?.tel ?? 'Non renseigné' },
              { label: 'Grade', value: enseignant?.grade?.grade ?? '—' },
            ].map((item) => (
              <div key={item.label} className="flex items-center justify-between px-6 py-4">
                <dt className="text-slate-500">{item.label}</dt>
                <dd className="font-medium text-slate-900">{item.value}</dd>
              </div>
            ))}
          </dl>
        </article>

        <article className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
          <div className="px-6 py-5 border-b border-slate-100">
            <h2 className="text-base font-semibold text-slate-900">Charge & indisponibilités</h2>
            <p className="text-sm text-slate-500">Calcul de charge et jours déclarés.</p>
          </div>
          <div className="px-6 py-5 space-y-4 text-sm text-slate-600">
            <div>
              <p className="text-slate-500">Charge de surveillance calculée</p>
              <p className="mt-1 text-4xl font-semibold text-slate-900">{chargeSurveillance ?? 0}</p>
              <p className="text-xs text-slate-400">
                (charge d'enseignement × 1.5) − séances des matières enseignées
              </p>
            </div>
            <div>
              <p className="text-slate-500">Jours d'indisponibilité</p>
              {unavailableDays.length === 0 ? (
                <p className="mt-1 font-medium text-slate-900">Aucun jour déclaré</p>
              ) : (
                <div className="mt-2 flex flex-wrap gap-2">
                  {unavailableDays.map((day) => (
                    <span key={day} className="inline-flex rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-800">
                      {day}
                    </span>
                  ))}
                </div>
              )}
            </div>
          </div>
        </article>
      </section>

      <section className="rounded-2xl bg-white shadow ring-1 ring-slate-200">
        <div className="px-6 py-5 border-b border-slate-100 sm:flex sm:items-center sm:justify-between">
          <div>
            <h2 className="text-base font-semibold text-slate-900">Matières enseignées</h2>
            <p className="text-sm text-slate-500">Disciplines associées à votre profil.</p>
          </div>
          <p className="mt-2 text-sm text-slate-500 sm:mt-0">{matieres.length} matière(s)</p>
        </div>
        {matieres.length === 0 ? (
          <div className="px-6 py-10 text-center text-sm text-slate-500">
            Aucune matière enregistrée.
          </div>
        ) : (
          <ul role="list" className="divide-y divide-slate-100">
            {matieres.map((matiere) => (
              <li key={matiere.id} className="px-6 py-4">
                <p className="text-sm font-semibold text-slate-900">{matiere.nom}</p>
                <p className="text-sm text-slate-500">Code : {matiere.code || '—'}</p>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}

export default Profile