# Module 3: School Management SQL Database Validation

This folder contains the SQL validation deliverables for Module 3 of the IndiaSkills 2025 State Competition Software Testing sample test project (`State Sample Test Project.pdf`, pages 6 to 8).

## Deliverable Files

| File | Purpose |
|---|---|
| `schema_and_seed.sql` | Exact DDL for `STUDENT`, `CLASS`, `TEACHER`, `SUBJECT`, and `EVALUATION` with primary and foreign keys, FK-consistent PDF Page 8 seed rows, and a commented extended validation block |
| `school_management_queries.sql` | Clean, portable SQL queries answering all four PDF Module 3 requirements plus the documented `INNER JOIN` variant for Query 3 |
| `validation_results.txt` | Captured execution output from Python `sqlite3` (3.50.4) verifying raw PDF Page 8 behavior, FK-consistent PDF sample data, and the extended validation dataset |
| `README.md` | Schema summary, query design notes, PDF Page 8 data anomaly details, and local execution commands |

## Database Schema Summary

Page 7 of the test specification defines five normalized tables:

1. `STUDENT` stores `Student_ID` (primary key), `Student_Name`, `Father_Name`, and `Contact_Email`.
2. `CLASS` stores `Class_ID` (primary key), `Class_Std`, and `Section`.
3. `TEACHER` stores `Teacher_ID` (primary key), `Teacher_Name`, `Qualification`, `Salary`, `DOB`, and `DOJ`.
4. `SUBJECT` stores `Subject_ID` (primary key), `Subject_Name`, `Class_IDFK` (foreign key referencing `CLASS.Class_ID`), and `Teacher_IDFK` (foreign key referencing `TEACHER.Teacher_ID`).
5. `EVALUATION` stores `EvaluationRecord_ID` (primary key), `Student_IDFK` (foreign key referencing `STUDENT.Student_ID`), `Class_IDFK` (foreign key referencing `CLASS.Class_ID`), `Teacher_IDFK` (foreign key referencing `TEACHER.Teacher_ID`), `Exam_Date`, `Max_Marks`, `Marks_Obtained`, `Result_Percent`, `Academic_Year`, and `Grade`.

## Query Design Summary

`school_management_queries.sql` answers the four API validation requirements from PDF page 6:

1. Query 1 joins `TEACHER` and `SUBJECT` on `Teacher_IDFK = Teacher_ID`, filters `Subject_Name = 'Maths'`, and uses `DISTINCT` so a teacher assigned to multiple Maths sections appears once.
2. Query 2 joins `CLASS` and `SUBJECT` on `Class_IDFK = Class_ID`, filters `Subject_Name = 'French'`, and returns distinct `Class_Std` and `Section` pairs.
3. Query 3 uses `CLASS` as the driving table with `LEFT JOIN EVALUATION ON e.Class_IDFK = c.Class_ID AND e.Academic_Year = '2019-2020'`, counting `COUNT(DISTINCT e.Student_IDFK)`. Placing the year filter inside the `ON` clause preserves classes that have zero 2019-2020 evaluations (`Second A`, `Second B`, `Third A`), while `COUNT(DISTINCT ...)` prevents double-counting students who have multiple subject evaluations in the same class and academic year (such as Kiran in `First A`). A commented `INNER JOIN` variant in `school_management_queries.sql` handles cases where zero-count classes should be omitted.
4. Query 4 computes per-teacher subject counts in a derived table and filters `HAVING COUNT(s.Subject_ID) = (SELECT MAX(subject_total) ...)`. Avoiding `LIMIT 1` or `TOP 1` keeps the query portable across SQLite, MySQL, and PostgreSQL while returning every teacher tied for the highest subject count.

## PDF Page 8 Sample Data Anomaly

The Excel sample data screenshot on page 8 of `State Sample Test Project.pdf` contains two foreign-key discrepancies in `EVALUATION` and one column-length discrepancy:

1. `EVALUATION.StudentIDFK` prints `2001` through `2004`, which are `SUBJECT.Subject_ID` values rather than `STUDENT.Student_ID` values (`1001` through `1004`).
2. `EVALUATION.TeacherIDFK` prints `2001` through `2003`, which are `SUBJECT.Subject_ID` values rather than `TEACHER.Teacher_ID` values (`4001` through `4003`).
3. Row `100000002` prints `Grade = 'A Plus'` (6 characters) while the page 7 schema declares `Grade CHAR(2)`. SQLite accepts `'A Plus'` under dynamic typing, whereas strict MySQL or PostgreSQL schemas require `VARCHAR(10)` if `'A Plus'` is loaded without abbreviation.

When `PRAGMA foreign_keys = ON` is active in SQLite, inserting the unadjusted page 8 `EVALUATION` rows raises `FOREIGN KEY constraint failed`. `schema_and_seed.sql` loads the FK-consistent mapping (`Student_IDFK` `1001` to `1004` and `Teacher_IDFK` `4001` to `4003`) so foreign key enforcement passes cleanly while Query 3 produces identical counts (`First A: 1`, `First B: 1`, `Second A: 0`, `Second B: 0`, `Third A: 0`).

Because the base page 8 sample contains no `'French'` subject and assigns each teacher one subject, `schema_and_seed.sql` also includes a delimited `[EXTENDED_DATASET_START]` to `[EXTENDED_DATASET_END]` comment block adding `'French'` (`2004`, `Second A`, `Meenu S`) and `'History'` (`2005`, `Second B`, `Ram Naik`). Running both datasets proves that Query 2 returns `Second | A` and Query 4 returns the two-way tie (`Meenu S` and `Ram Naik` with 2 subjects each).

## Local Validation Command

Run the following PowerShell command from `XX_Module_3` to execute `schema_and_seed.sql` and all queries in `school_management_queries.sql` against an in-memory SQLite database with foreign keys enabled:

```powershell
python -c "
import re, sqlite3
from pathlib import Path

conn = sqlite3.connect(':memory:')
conn.execute('PRAGMA foreign_keys = ON;')
conn.executescript(Path('schema_and_seed.sql').read_text(encoding='utf-8'))

sql_text = Path('school_management_queries.sql').read_text(encoding='utf-8')
sql_text = re.sub(r'/\*.*?\*/', '', sql_text, flags=re.DOTALL)
lines = [l for l in sql_text.splitlines() if not l.strip().startswith('--')]
queries = [q.strip() for q in '\n'.join(lines).split(';') if q.strip()]

for i, q in enumerate(queries, 1):
    cur = conn.execute(q)
    print(f'Q{i}:', cur.fetchall())
"
```

Observed output on the base FK-consistent PDF sample data:

```text
Q1: [(4001, 'Meenu S')]
Q2: []
Q3: [('First', 'A', 1), ('First', 'B', 1), ('Second', 'A', 0), ('Second', 'B', 0), ('Third', 'A', 0)]
Q4: [('Jai R', 1), ('Meenu S', 1), ('Ram Naik', 1)]
```

See `validation_results.txt` for the full formatted tables covering the raw page 8 check, base FK-consistent PDF sample run, Query 3 `INNER JOIN` comparison, and extended dataset run.
