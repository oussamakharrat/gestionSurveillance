-- Professor Timetable Query
-- Shows each professor's exam surveillance schedule based on their voeux

SELECT
    e.nom AS 'Last Name',
    e.prenom AS 'First Name',
    e.grade AS 'Grade',
    se.date_heure AS 'Exam Date & Time',
    v.priorite AS 'Priority',
    CASE
        WHEN v.priorite = 1 THEN 'High Priority'
        WHEN v.priorite = 2 THEN 'Medium Priority'
        WHEN v.priorite = 3 THEN 'Low Priority'
        ELSE 'Unknown'
    END AS 'Priority Level',
    se.surveillants_requis AS 'Required Supervisors',
    ce.nom AS 'Exam Calendar',
    ce.annee_scolaire AS 'Academic Year'
FROM
    enseignant e
INNER JOIN
    voeu v ON e.id = v.enseignant_id
INNER JOIN
    seance_examen se ON v.seance_examen_id = se.id
LEFT JOIN
    calendrier_examen ce ON se.calendrier_examen_id = ce.id
ORDER BY
    e.nom, e.prenom, v.priorite, se.date_heure;

-- Alternative view: Grouped by professor
SELECT
    CONCAT(e.nom, ' ', e.prenom) AS 'Professor Name',
    e.grade AS 'Grade',
    COUNT(v.id) AS 'Total Preferences',
    GROUP_CONCAT(
        CONCAT(
            DATE_FORMAT(se.date_heure, '%Y-%m-%d %H:%i'),
            ' (Priority: ', v.priorite, ')'
        )
        ORDER BY v.priorite, se.date_heure
        SEPARATOR '; '
    ) AS 'Scheduled Sessions'
FROM
    enseignant e
LEFT JOIN
    voeu v ON e.id = v.enseignant_id
LEFT JOIN
    seance_examen se ON v.seance_examen_id = se.id
GROUP BY
    e.id, e.nom, e.prenom, e.grade
ORDER BY
    e.nom, e.prenom;

-- Professor availability summary
SELECT
    e.nom AS 'Last Name',
    e.prenom AS 'First Name',
    e.charge_enseignement AS 'Teaching Load',
    COUNT(v.id) AS 'Submitted Preferences',
    ROUND((COUNT(v.id) * 1.0 / NULLIF(e.charge_enseignement, 0)) * 100, 2) AS 'Preference Ratio %'
FROM
    enseignant e
LEFT JOIN
    voeu v ON e.id = v.enseignant_id
GROUP BY
    e.id, e.nom, e.prenom, e.charge_enseignement
ORDER BY
    e.nom, e.prenom;