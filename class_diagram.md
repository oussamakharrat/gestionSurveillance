# Diagramme de Classes pour Gestion des Surveillances de Séances d'Examens

## Classes Identifiées
- **Enseignant**: Représente un enseignant avec des attributs comme le nom, le grade, la charge d'enseignement, etc.
- **Matiere**: Représente une matière enseignée par les enseignants.
- **SeanceExamen**: Représente une séance d'examen avec la date, l'heure, les surveillants requis, etc.
- **Epreuve**: Représente une épreuve avec le nom, la classe, la matière, etc.
- **Voeu**: Représente le vœu d'un enseignant pour une séance de surveillance.
- **CalendrierExamen**: Représente le calendrier général des examens.
- **ResponsableSE**: Représente le responsable du service des examens.

## Relations
- Enseignant enseigne Matiere (plusieurs-à-plusieurs)
- SeanceExamen contient Epreuve (un-à-plusieurs)
- Enseignant exprime Voeu pour SeanceExamen (plusieurs-à-plusieurs via Voeu)
- ResponsableSE gère CalendrierExamen
- CalendrierExamen contient SeanceExamen
