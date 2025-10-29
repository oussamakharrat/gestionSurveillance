# Sample JSON Bodies for API Testing

## 1. Create ResponsableSE (Responsible for Exam Services)
**Endpoint:** `POST /api/responsables`

```json
{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@university.edu",
  "calendriersExamen": []
}
```

## 2. Create CalendrierExamen (Exam Calendar)
```json
{
  "nom": "Calendrier Examens Semestre 1",
  "anneeScolaire": "2024-2025",
  "seancesExamen": [],
  "responsableSE": null
}
```

## 3. Create Matiere (Subject)
```json
{
  "nom": "Mathematics",
  "code": "MATH101"
}
```

## 4. Create Enseignant (Teacher)
```json
{
  "nom": "Martin",
  "prenom": "Marie",
  "grade": "Professeur",
  "chargeEnseignement": 200,
  "matieres": [],
  "voeux": []
}
```

## 5. Create Epreuve (Exam/Test)
```json
{
  "nom": "Final Exam Mathematics",
  "classe": "L2 Informatique",
  "matiere": {
    "id": 1
  }
}
```

## 6. Create SeanceExamen (Exam Session)
```json
{
  "dateHeure": "2025-01-15T09:00:00",
  "surveillantsRequis": 2,
  "epreuves": [],
  "voeux": [],
  "calendrierExamen": null,
  "surveillants": []
}
```

## 7. Create Voeu (Wish/Preference)
```json
{
  "priorite": 1,
  "enseignant": {
    "id": 1
  },
  "seanceExamen": {
    "id": 1
  }
}
```

## API Endpoints Summary

### POST Endpoints:
- `POST /api/responsables` - Create ResponsableSE
- `POST /api/calendriers` - Create calendar
- `POST /api/enseignants` - Create teacher
- `POST /api/seances` - Create exam session
- `POST /api/voeux` - Create wish

### Special Endpoints:
- `POST /api/surveillance/assign` - Assign surveillants (no body required)

### Usage Notes:
1. Create entities in order: ResponsableSE → CalendrierExamen → Matiere → Enseignant → Epreuve → SeanceExamen → Voeu
2. Use the returned IDs from POST responses in subsequent requests
3. Date format: ISO 8601 (e.g., "2025-01-15T09:00:00")
4. Priority values for Voeu: 1, 2, or 3 (1 being highest priority)