-- Based on State Sample Test Project schema diagram, page 7.
-- Academic_Year belongs to EVALUATION in the supplied diagram.
-- 1. Teachers taking Maths
SELECT DISTINCT t.Teacher_Name
FROM TEACHER t JOIN SUBJECT s ON s.Teacher_IDFK=t.Teacher_ID
WHERE s.Subject_Name='Maths';

-- 2. Class standard and section where French is taught
SELECT DISTINCT c.Class_Std,c.Section
FROM CLASS c JOIN SUBJECT s ON s.Class_IDFK=c.Class_ID
WHERE s.Subject_Name='French'
ORDER BY c.Class_Std,c.Section;

-- 3. Student count in each class/section for 2019-2020.
-- DISTINCT avoids counting multiple evaluation rows for one student.
SELECT c.Class_Std,c.Section,COUNT(DISTINCT e.Student_IDFK) AS Student_Count
FROM EVALUATION e JOIN CLASS c ON c.Class_ID=e.Class_IDFK
WHERE e.Academic_Year='2019-2020'
GROUP BY c.Class_Std,c.Section
ORDER BY c.Class_Std,c.Section;

-- 4. Teacher(s) with maximum number of subjects; ties are included.
SELECT t.Teacher_Name,COUNT(s.Subject_ID) AS Subject_Count
FROM TEACHER t JOIN SUBJECT s ON s.Teacher_IDFK=t.Teacher_ID
GROUP BY t.Teacher_ID,t.Teacher_Name
HAVING COUNT(s.Subject_ID)=(
 SELECT MAX(subject_total) FROM (
  SELECT COUNT(*) AS subject_total FROM SUBJECT GROUP BY Teacher_IDFK
 ) counts_by_teacher
);
