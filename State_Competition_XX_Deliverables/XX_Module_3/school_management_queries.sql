-- ============================================================================
-- IndiaSkills 2025 State Competition - Software Testing (Module 3)
-- School Management Database Validation Queries
-- Source: State Sample Test Project.pdf (Pages 6-8)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Query 1: Get the list of Teachers who are taking "Maths"
-- Joins TEACHER to SUBJECT on Teacher_IDFK and removes duplicates with
-- DISTINCT in case a teacher teaches Maths to multiple classes/sections.
-- ----------------------------------------------------------------------------
SELECT DISTINCT
    t.Teacher_ID,
    t.Teacher_Name
FROM TEACHER t
INNER JOIN SUBJECT s
    ON s.Teacher_IDFK = t.Teacher_ID
WHERE s.Subject_Name = 'Maths'
ORDER BY t.Teacher_Name;

-- ----------------------------------------------------------------------------
-- Query 2: Get the list of class and section where "French" is being taught
-- Joins CLASS to SUBJECT on Class_IDFK and removes duplicates with DISTINCT.
-- ----------------------------------------------------------------------------
SELECT DISTINCT
    c.Class_Std,
    c.Section
FROM CLASS c
INNER JOIN SUBJECT s
    ON s.Class_IDFK = c.Class_ID
WHERE s.Subject_Name = 'French'
ORDER BY c.Class_Std, c.Section;

-- ----------------------------------------------------------------------------
-- Query 3: Get the count of students in each class (std and sec) in the
-- academic year 2019-2020
-- Uses LEFT JOIN with the Academic_Year predicate in the ON clause so every
-- class in CLASS appears in the output (returning 0 for classes with no
-- 2019-2020 evaluations). COUNT(DISTINCT e.Student_IDFK) ensures a student
-- evaluated across multiple subjects in the same class/year is counted once.
-- ----------------------------------------------------------------------------
SELECT
    c.Class_Std,
    c.Section,
    COUNT(DISTINCT e.Student_IDFK) AS Student_Count
FROM CLASS c
LEFT JOIN EVALUATION e
    ON e.Class_IDFK = c.Class_ID
   AND e.Academic_Year = '2019-2020'
GROUP BY c.Class_ID, c.Class_Std, c.Section
ORDER BY c.Class_Std, c.Section;

/*
-- Alternative Query 3 (INNER JOIN non-zero-only variant):
-- Use this variant if the API specification requires omitting classes that have
-- zero enrolled/evaluated students in 2019-2020.
SELECT
    c.Class_Std,
    c.Section,
    COUNT(DISTINCT e.Student_IDFK) AS Student_Count
FROM CLASS c
INNER JOIN EVALUATION e
    ON e.Class_IDFK = c.Class_ID
WHERE e.Academic_Year = '2019-2020'
GROUP BY c.Class_ID, c.Class_Std, c.Section
ORDER BY c.Class_Std, c.Section;
*/

-- ----------------------------------------------------------------------------
-- Query 4: Get the teacher name who is taking maximum number of subjects
-- Portable tie-safe query without LIMIT 1 or TOP 1: computes per-teacher
-- subject counts in a derived table and returns all teachers whose subject
-- count equals the global maximum.
-- ----------------------------------------------------------------------------
SELECT
    t.Teacher_Name,
    COUNT(s.Subject_ID) AS Subject_Count
FROM TEACHER t
INNER JOIN SUBJECT s
    ON s.Teacher_IDFK = t.Teacher_ID
GROUP BY t.Teacher_ID, t.Teacher_Name
HAVING COUNT(s.Subject_ID) = (
    SELECT MAX(subject_total)
    FROM (
        SELECT COUNT(Subject_ID) AS subject_total
        FROM SUBJECT
        GROUP BY Teacher_IDFK
    ) teacher_subject_counts
)
ORDER BY t.Teacher_Name;
