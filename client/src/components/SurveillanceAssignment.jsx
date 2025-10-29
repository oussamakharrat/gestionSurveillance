import { useState } from 'react'
import { useSelector } from 'react-redux'
import axios from 'axios'

const SurveillanceAssignment = () => {
  const seances = useSelector((state) => state.seances.list)
  const [assignmentResults, setAssignmentResults] = useState([])
  const [loading, setLoading] = useState(false)

  const handleAssignSurveillance = async () => {
    setLoading(true)
    try {
      const response = await axios.post('http://localhost:8080/api/surveillance/assign')
      setAssignmentResults(response.data || 'Surveillance assigned successfully')
    } catch (error) {
      setAssignmentResults('Error assigning surveillance: ' + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">Assignation de Surveillance</h1>

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Assigner les Surveillants</h2>
        <p className="mb-4 text-gray-600">
          Cette action assignera automatiquement les surveillants aux séances d'examen
          en fonction des vœux exprimés par les enseignants (par ordre de priorité).
        </p>
        <button
          onClick={handleAssignSurveillance}
          disabled={loading}
          className="bg-green-600 text-white px-6 py-3 rounded hover:bg-green-700 disabled:opacity-50"
        >
          {loading ? 'Assignation en cours...' : 'Assigner la Surveillance'}
        </button>
      </div>

      {assignmentResults && (
        <div className="bg-white p-6 rounded-lg shadow-md">
          <h2 className="text-xl font-semibold mb-4">Résultats de l'Assignation</h2>
          <pre className="bg-gray-100 p-4 rounded overflow-x-auto">
            {typeof assignmentResults === 'string' ? assignmentResults : JSON.stringify(assignmentResults, null, 2)}
          </pre>
        </div>
      )}

      <div className="bg-white p-6 rounded-lg shadow-md">
        <h2 className="text-xl font-semibold mb-4">Séances avec Surveillants Assignés</h2>
        <table className="w-full table-auto">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2">Date et Heure</th>
              <th className="px-4 py-2">Surveillants Requis</th>
              <th className="px-4 py-2">Surveillants Assignés</th>
            </tr>
          </thead>
          <tbody>
            {seances.map((seance) => (
              <tr key={seance.id} className="border-b">
                <td className="px-4 py-2">{new Date(seance.dateHeure).toLocaleString()}</td>
                <td className="px-4 py-2">{seance.surveillantsRequis}</td>
                <td className="px-4 py-2">
                  {seance.surveillants && seance.surveillants.length > 0 ? (
                    <ul className="list-disc list-inside">
                      {seance.surveillants.map((surveillant) => (
                        <li key={surveillant.id}>
                          {surveillant.nom} {surveillant.prenom}
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <span className="text-red-500">Aucun surveillant assigné</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default SurveillanceAssignment