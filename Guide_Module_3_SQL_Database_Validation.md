# Guide: Module 3 School Management SQL Database Validation

This guide documents the end-to-end process used to build, verify, and package the Module 3 SQL validation deliverables for the IndiaSkills 2025 State Competition Software Testing sample test project (`State Sample Test Project.pdf`, pages 6 to 8). Every command, SQL script, Python validation script, and output table in this guide comes directly from the verified files in `State_Competition_XX_Deliverables\XX_Module_3\`.

---

## 1. Objective, Prerequisites, and Tool Versions (Step 0)

Module 3 requires clean, standard SQL queries that answer four School Management Database questions from PDF page 6 against the five-table relational schema on page 7 and the sample dataset on page 8. You load the schema and sample rows into a local relational database engine, verify query correctness, audit data integrity constraints, and save the final SQL and execution evidence inside `XX_Module_3\`.

### 1.1 Relational Database Options and Verified Local Toolchain

You can validate the SQL scripts on any standard relational database management system. Python's built-in `sqlite3` module provides a zero-install relational engine that enforces foreign keys when `PRAGMA foreign_keys = ON;` is executed, making it ideal for reproducible automated checks in a competition environment.

| Tool | Verified Version / Role | Verification Command |
|---|---|---|
| Python `sqlite3` | Python `3.13.12`, SQLite `3.50.4` (primary local validator) | `python -c "import sqlite3; print(sqlite3.sqlite_version)"` |
| MySQL | MySQL `8.0+` (optional alternate server engine) | `mysql -V` |
| PostgreSQL | PostgreSQL `14+` (optional alternate server engine) | `psql -V` |
| DB Browser for SQLite | Optional GUI client for visual table browsing | Launch DB Browser for SQLite and open `.db` file |

Run these commands in PowerShell to confirm Python and SQLite are available before creating any SQL files:

```powershell
python -V
python -c "import sqlite3; print(sqlite3.sqlite_version)"
```

Observed output on the verified workstation:

```text
Python 3.13.12
3.50.4
```

### 1.2 Reading an Entity-Relationship Diagram Systematically

Before writing a single `CREATE TABLE` statement or `SELECT` query, read the competition ER diagram and schema table in four passes:

1. List every entity (table) and note its columns and declared data types (`INT`, `BIGINT`, `VARCHAR`, `CHAR`, `DECIMAL`, `DATE`). Watch for fixed-width columns such as `CHAR(2)` or `CHAR(1)` that may reject longer sample strings on strict database engines.
2. Identify the primary key (PK) of each table (`Student_ID`, `Class_ID`, `Teacher_ID`, `Subject_ID`, `EvaluationRecord_ID`). Confirm whether keys are numeric or string and whether the sample data supplies explicit IDs instead of auto-incremented values.
3. Trace every foreign key (FK) arrow from child table to parent table. In the School Management schema, `SUBJECT` references `CLASS` (`Class_IDFK` to `Class_ID`) and `TEACHER` (`Teacher_IDFK` to `Teacher_ID`), while `EVALUATION` references `STUDENT` (`Student_IDFK` to `Student_ID`), `CLASS` (`Class_IDFK` to `Class_ID`), and `TEACHER` (`Teacher_IDFK` to `Teacher_ID`).
4. Map table cardinalities to understand multiplicity before writing aggregations. Each `CLASS` can have many `SUBJECT` rows (`1:N`), and each `TEACHER` can teach many `SUBJECT` rows (`1:N`). `EVALUATION` acts as a multi-parent transactional table (`M:N` across students, classes, teachers, and exam dates), so a single student can have multiple evaluation rows in the same class and academic year.

---

## 2. Sequential Build Sequence (Step 1 through Final Packaging)

Follow these steps in order so schema creation, data auditing, query verification, and archive packaging stay synchronized.

### Step 1: Analyze the Five-Table School Management Schema

PDF page 7 defines five normalized tables with explicit primary keys and foreign-key naming (`*IDFK`):

1. `STUDENT` stores `Student_ID` (`INT`, PK), `Student_Name` (`VARCHAR(50)`), `Father_Name` (`VARCHAR(50)`), and `Contact_Email` (`VARCHAR(100)`).
2. `CLASS` stores `Class_ID` (`INT`, PK), `Class_Std` (`VARCHAR(20)`), and `Section` (`CHAR(1)`).
3. `TEACHER` stores `Teacher_ID` (`INT`, PK), `Teacher_Name` (`VARCHAR(50)`), `Qualification` (`VARCHAR(50)`), `Salary` (`DECIMAL(10, 2)`), `DOB` (`DATE`), and `DOJ` (`DATE`).
4. `SUBJECT` stores `Subject_ID` (`INT`, PK), `Subject_Name` (`VARCHAR(50)`), `Class_IDFK` (`INT`, FK referencing `CLASS.Class_ID`), and `Teacher_IDFK` (`INT`, FK referencing `TEACHER.Teacher_ID`).
5. `EVALUATION` stores `EvaluationRecord_ID` (`BIGINT`, PK), `Student_IDFK` (`INT`, FK referencing `STUDENT.Student_ID`), `Class_IDFK` (`INT`, FK referencing `CLASS.Class_ID`), `Teacher_IDFK` (`INT`, FK referencing `TEACHER.Teacher_ID`), `Exam_Date` (`DATE`), `Max_Marks` (`INT`), `Marks_Obtained` (`INT`), `Result_Percent` (`DECIMAL(5, 2)`), `Academic_Year` (`VARCHAR(10)`), and `Grade` (`CHAR(2)`).

Create the deliverable workspace folder if it does not exist:

```powershell
New-Item -ItemType Directory -Force "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_3" | Out-Null
```

### Step 2: Audit the PDF Page 8 Sample Data Before Loading

Inspecting the sample tables on PDF page 8 reveals three concrete discrepancies between the printed Excel rows and the page 7 relational schema:

1. In `EVALUATION`, the PDF prints `StudentIDFK` values `2001` through `2004`. Those IDs belong to `SUBJECT.Subject_ID` (`2001..2003`), whereas valid `STUDENT.Student_ID` values are `1001` through `1004` (`Kiran`, `Hari`, `Binu`, `Shilpa`).
2. In `EVALUATION`, the PDF prints `TeacherIDFK` values `2001` through `2003`. Again, those are `SUBJECT.Subject_ID` values instead of `TEACHER.Teacher_ID` values (`4001` for `Meenu S`, `4002` for `Ram Naik`, `4003` for `Jai R`). When `PRAGMA foreign_keys = ON;` is active, inserting the unadjusted page 8 `EVALUATION` rows fails with `FOREIGN KEY constraint failed`.
3. Row `100000002` prints `Grade = 'A Plus'` (6 characters) while the page 7 DDL specifies `Grade CHAR(2)`. SQLite dynamic typing accepts `'A Plus'` without truncation, while strict SQL engines such as MySQL 8+ or PostgreSQL raise a string-length error unless you widen the column to `VARCHAR(10)` or abbreviate the grade.

The base sample data also leaves two query edge cases untested if you stop at the page 8 rows alone:

1. `SUBJECT` contains only `'Maths'` (`2001`) and `'Science'` (`2002`, `2003`). No `'French'` row exists, so Query 2 returns 0 rows on the base dataset.
2. Each of the three teachers (`4001`, `4002`, `4003`) teaches exactly 1 subject, so Query 4 produces a three-way tie at count `1`.

To test both exact PDF fidelity and non-empty query coverage, validate both datasets: an FK-consistent base seed (`Student_IDFK` mapped `2001->1001`..`2004->1004` and `Teacher_IDFK` mapped `2001->4001`..`2003->4003`) plus an optional extended block adding `'French'` (`2004`) and `'History'` (`2005`).

### Step 3: Draft `schema_and_seed.sql`

Structure `schema_and_seed.sql` in three clear blocks:

1. Enable SQLite foreign keys (`PRAGMA foreign_keys = ON;`) and drop existing tables in reverse dependency order (`EVALUATION`, `SUBJECT`, `TEACHER`, `CLASS`, `STUDENT`) so re-runs stay idempotent.
2. Define all five `CREATE TABLE` statements matching PDF page 7 column names, types, and named foreign-key constraints (`fk_subject_class`, `fk_subject_teacher`, `fk_eval_student`, `fk_eval_class`, `fk_eval_teacher`).
3. Insert parent tables first (`STUDENT`, `CLASS`, `TEACHER`), then child tables (`SUBJECT`, `EVALUATION`) using the FK-consistent page 8 mapping, followed by a delimited comment block (`[EXTENDED_DATASET_START]` to `[EXTENDED_DATASET_END]`) containing `Subject_ID` `2004` (`'French'`, `3003`, `4001`) and `2005` (`'History'`, `3004`, `4002`).

### Step 4: Build Each of the Four Required Queries One by One

Draft `school_management_queries.sql` systematically for the four API/database requirements on PDF page 6:

1. Query 1 retrieves teachers taking `'Maths'`. Join `TEACHER t` to `SUBJECT s` on `s.Teacher_IDFK = t.Teacher_ID`, filter `WHERE s.Subject_Name = 'Maths'`, and apply `SELECT DISTINCT t.Teacher_ID, t.Teacher_Name` so a teacher assigned to `'Maths'` across multiple sections appears once.
2. Query 2 retrieves class and section where `'French'` is taught. Join `CLASS c` to `SUBJECT s` on `s.Class_IDFK = c.Class_ID`, filter `WHERE s.Subject_Name = 'French'`, and apply `SELECT DISTINCT c.Class_Std, c.Section` ordered by `c.Class_Std, c.Section`.
3. Query 3 counts students per class (`Class_Std`, `Section`) in `'2019-2020'`. Drive the query from `CLASS c` with `LEFT JOIN EVALUATION e ON e.Class_IDFK = c.Class_ID AND e.Academic_Year = '2019-2020'` and aggregate with `COUNT(DISTINCT e.Student_IDFK) AS Student_Count`. Placing `e.Academic_Year = '2019-2020'` inside the `ON` clause keeps classes with zero 2019-2020 evaluations (`Second A`, `Second B`, `Third A`) in the result with a count of `0`; moving that filter into `WHERE` would discard zero-count classes. Using `COUNT(DISTINCT e.Student_IDFK)` ensures a student evaluated across two subjects in the same class and year (such as student `1001` Kiran in `First A` across rows `100000001` and `100000002`) counts once instead of twice. Keep the `INNER JOIN` variant documented in a SQL block comment in case a specification requests non-zero classes only.
4. Query 4 finds the teacher(s) taking the maximum number of subjects. Group `TEACHER t` joined to `SUBJECT s` by `t.Teacher_ID, t.Teacher_Name`, then filter with `HAVING COUNT(s.Subject_ID) = (SELECT MAX(subject_total) FROM (SELECT COUNT(Subject_ID) AS subject_total FROM SUBJECT GROUP BY Teacher_IDFK) teacher_subject_counts)`. Avoid `ORDER BY ... DESC LIMIT 1` or `TOP 1`, because `LIMIT 1` drops tied top teachers and fails portability across SQL dialects.

### Step 5: Validate Locally Against Base and Extended Datasets

Run a Python `sqlite3` validation pass against four scenarios:

1. Section 1A loads the raw PDF page 8 `EVALUATION` rows with `PRAGMA foreign_keys = ON;` and asserts `sqlite3.IntegrityError` (`FOREIGN KEY constraint failed`) to prove the PDF typo is real and caught by referential integrity.
2. Section 1B loads the raw PDF page 8 rows with `PRAGMA foreign_keys = OFF;` and executes all four queries plus the `INNER JOIN` Query 3 variant.
3. Section 2 loads `schema_and_seed.sql` as written (`PRAGMA foreign_keys = ON;`) and asserts exact expected outputs on the FK-consistent page 8 data.
4. Section 3 executes the `[EXTENDED_DATASET_START]`..`[EXTENDED_DATASET_END]` inserts under `PRAGMA foreign_keys = ON;` and asserts that Query 2 returns `[('Second', 'A')]` and Query 4 returns the two-way tie `[('Meenu S', 2), ('Ram Naik', 2)]`.

Save the complete formatted output to `XX_Module_3\validation_results.txt`.

### Step 6: Save Clean Deliverables in `XX_Module_3\`

Confirm `State_Competition_XX_Deliverables\XX_Module_3\` contains these exact four files:

1. `schema_and_seed.sql`
2. `school_management_queries.sql`
3. `validation_results.txt`
4. `README.md`

### Step 7: Final Packaging (`XX_Deliverables.zip`)

Package `XX_Module_1/`, `XX_Module_2/`, and `XX_Module_3/` into `State_Competition_XX_Deliverables\XX_Deliverables.zip` using Python `zipfile` (`ZIP_DEFLATED`), excluding compiled bytecode directories `XX_Module_1/automation-project/target/classes/` and `XX_Module_1/automation-project/target/test-classes/` while preserving all source code, `pom.xml`, `testng-*.xml`, Excel workbooks, `testdata/`, `reports/`, `logs/`, `screenshots/`, Module 2 Postman artifacts, and Module 3 SQL deliverables. Verify archive integrity with `ZipFile.testzip() is None`.

---

## 3. Complete A-to-Z Copy-Pasteable Files

Every file listing below matches the verified files in `State_Competition_XX_Deliverables\XX_Module_3\` character-for-character, followed by the complete Python validation runner script.

### 3.1 `State_Competition_XX_Deliverables\XX_Module_3\schema_and_seed.sql`

```sql
-- ============================================================================
-- IndiaSkills 2025 State Competition - Software Testing (Module 3)
-- School Management Database Schema and Sample Seed Data
-- Source: State Sample Test Project.pdf (Pages 7-8)
-- Compatible with SQLite 3 (PRAGMA foreign_keys = ON), MySQL 8+, PostgreSQL
-- ============================================================================

-- Enable foreign key enforcement in SQLite
PRAGMA foreign_keys = ON;

-- Clean reset in reverse foreign-key dependency order
DROP TABLE IF EXISTS EVALUATION;
DROP TABLE IF EXISTS SUBJECT;
DROP TABLE IF EXISTS TEACHER;
DROP TABLE IF EXISTS CLASS;
DROP TABLE IF EXISTS STUDENT;

-- ============================================================================
-- 1. EXACT DDL FROM PDF PAGE 7
-- ============================================================================

CREATE TABLE STUDENT (
    Student_ID    INT          PRIMARY KEY,
    Student_Name  VARCHAR(50)  NOT NULL,
    Father_Name   VARCHAR(50),
    Contact_Email VARCHAR(100)
);

CREATE TABLE CLASS (
    Class_ID  INT         PRIMARY KEY,
    Class_Std VARCHAR(20) NOT NULL,
    Section   CHAR(1)     NOT NULL
);

CREATE TABLE TEACHER (
    Teacher_ID    INT            PRIMARY KEY,
    Teacher_Name  VARCHAR(50)    NOT NULL,
    Qualification VARCHAR(50),
    Salary        DECIMAL(10, 2),
    DOB           DATE,
    DOJ           DATE
);

CREATE TABLE SUBJECT (
    Subject_ID   INT         PRIMARY KEY,
    Subject_Name VARCHAR(50) NOT NULL,
    Class_IDFK   INT         NOT NULL,
    Teacher_IDFK INT         NOT NULL,
    CONSTRAINT fk_subject_class
        FOREIGN KEY (Class_IDFK) REFERENCES CLASS (Class_ID),
    CONSTRAINT fk_subject_teacher
        FOREIGN KEY (Teacher_IDFK) REFERENCES TEACHER (Teacher_ID)
);

CREATE TABLE EVALUATION (
    EvaluationRecord_ID BIGINT        PRIMARY KEY,
    Student_IDFK        INT           NOT NULL,
    Class_IDFK          INT           NOT NULL,
    Teacher_IDFK        INT           NOT NULL,
    Exam_Date           DATE,
    Max_Marks           INT,
    Marks_Obtained      INT,
    Result_Percent      DECIMAL(5, 2),
    Academic_Year       VARCHAR(10)   NOT NULL,
    Grade               CHAR(2),
    CONSTRAINT fk_eval_student
        FOREIGN KEY (Student_IDFK) REFERENCES STUDENT (Student_ID),
    CONSTRAINT fk_eval_class
        FOREIGN KEY (Class_IDFK) REFERENCES CLASS (Class_ID),
    CONSTRAINT fk_eval_teacher
        FOREIGN KEY (Teacher_IDFK) REFERENCES TEACHER (Teacher_ID)
);

-- ============================================================================
-- 2. PDF PAGE 8 SAMPLE DATA (FK-CONSISTENT MAPPING)
-- ============================================================================
-- IMPORTANT DATA ANOMALY NOTE (PDF Page 8 Excel Sample Table):
--   1. In PDF Page 8, the EVALUATION table lists StudentIDFK as 2001..2004
--      (which are SUBJECT.Subject_ID values instead of STUDENT.Student_ID
--      1001..1004) and TeacherIDFK as 2001..2003 (SUBJECT.Subject_ID values
--      instead of TEACHER.Teacher_ID 4001..4003).
--   2. Raw Page 8 EVALUATION rows fail foreign key validation when
--      PRAGMA foreign_keys = ON is enabled. Below are the FK-consistent rows
--      mapping Student_IDFK (2001->1001 .. 2004->1004) and Teacher_IDFK
--      (2001->4001, 2002->4002, 2003->4003).
--   3. Page 8 also contains Grade = 'A Plus' (6 chars) in row 100000002 while
--      Page 7 specifies Grade CHAR(2). SQLite stores 'A Plus' without error;
--      strict SQL engines such as MySQL or PostgreSQL require VARCHAR(10) if
--      'A Plus' is loaded without truncation.
-- ============================================================================

INSERT INTO STUDENT (Student_ID, Student_Name, Father_Name, Contact_Email) VALUES
    (1001, 'Kiran',  NULL, NULL),
    (1002, 'Hari',   NULL, NULL),
    (1003, 'Binu',   NULL, NULL),
    (1004, 'Shilpa', NULL, NULL);

INSERT INTO CLASS (Class_ID, Class_Std, Section) VALUES
    (3001, 'First',  'A'),
    (3002, 'First',  'B'),
    (3003, 'Second', 'A'),
    (3004, 'Second', 'B'),
    (3005, 'Third',  'A');

INSERT INTO TEACHER (Teacher_ID, Teacher_Name, Qualification, Salary, DOB, DOJ) VALUES
    (4001, 'Meenu S',  'B Sc',  50000.00, NULL, NULL),
    (4002, 'Ram Naik', 'B Sc',  50000.00, NULL, NULL),
    (4003, 'Jai R',    'M Phl', 60000.00, NULL, NULL);

INSERT INTO SUBJECT (Subject_ID, Subject_Name, Class_IDFK, Teacher_IDFK) VALUES
    (2001, 'Maths',   3001, 4001),
    (2002, 'Science', 3001, 4002),
    (2003, 'Science', 3002, 4003);

INSERT INTO EVALUATION (
    EvaluationRecord_ID, Student_IDFK, Class_IDFK, Teacher_IDFK,
    Exam_Date, Max_Marks, Marks_Obtained, Result_Percent, Academic_Year, Grade
) VALUES
    (100000001, 1001, 3001, 4001, NULL, NULL, NULL, NULL, '2019-2020', 'A'),
    (100000002, 1001, 3001, 4002, NULL, NULL, NULL, NULL, '2019-2020', 'A Plus'),
    (100000003, 1002, 3002, 4002, NULL, NULL, NULL, NULL, '2019-2020', 'A'),
    (100000004, 1003, 3003, 4003, NULL, NULL, NULL, NULL, '2018-2019', 'B'),
    (100000005, 1003, 3003, 4001, NULL, NULL, NULL, NULL, '2018-2019', 'C'),
    (100000006, 1004, 3001, 4002, NULL, NULL, NULL, NULL, '2018-2019', 'C');

-- ============================================================================
-- 3. EXTENDED VALIDATION DATASET (OPTIONAL / FOR FULL NON-EMPTY COVERAGE)
-- ============================================================================
-- In the base PDF Page 8 sample data:
--   * No 'French' subject exists (Query 2 returns 0 rows).
--   * Every teacher takes 1 subject (Query 4 returns a 3-way tie at 1).
-- Execute the statements below after the base seed to verify Query 2 with a
-- real 'French' class/section and Query 4 with a multi-subject tie (2 each for
-- Meenu S and Ram Naik vs. 1 for Jai R), all under PRAGMA foreign_keys = ON.
--
-- [EXTENDED_DATASET_START]
-- INSERT INTO SUBJECT (Subject_ID, Subject_Name, Class_IDFK, Teacher_IDFK) VALUES
--     (2004, 'French',  3003, 4001),
--     (2005, 'History', 3004, 4002);
-- [EXTENDED_DATASET_END]
```

### 3.2 `State_Competition_XX_Deliverables\XX_Module_3\school_management_queries.sql`

```sql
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
```

### 3.3 Python `sqlite3` Validation Runner Script (`validate_sql.py`)

Run this script from inside `XX_Module_3\` to reproduce `validation_results.txt` across Section 1A, Section 1B, Section 2, and Section 3 with strict assertions:

```python
import re
import sqlite3
from pathlib import Path

BASE_DIR = Path(".")
SEED_SQL = (BASE_DIR / "schema_and_seed.sql").read_text(encoding="utf-8")
QUERIES_SQL = (BASE_DIR / "school_management_queries.sql").read_text(encoding="utf-8")


def extract_main_queries(sql_text: str) -> list[str]:
    without_block_comments = re.sub(r"/\*.*?\*/", "", sql_text, flags=re.DOTALL)
    lines = [
        line
        for line in without_block_comments.splitlines()
        if not line.strip().startswith("--")
    ]
    return [stmt.strip() for stmt in "\n".join(lines).split(";") if stmt.strip()]


def extract_inner_join_variant(sql_text: str) -> str:
    match = re.search(r"/\*(.*?)\*/", sql_text, flags=re.DOTALL)
    if not match:
        raise ValueError("Missing commented Query 3 INNER JOIN variant")
    lines = [
        line
        for line in match.group(1).splitlines()
        if not line.strip().startswith("--")
    ]
    return "\n".join(lines).strip().rstrip(";")


def format_table(headers: list[str], rows: list[tuple]) -> str:
    widths = [len(h) for h in headers]
    for row in rows:
        for idx, value in enumerate(row):
            widths[idx] = max(widths[idx], len(str(value)))
    border = "+-" + "-+-".join("-" * w for w in widths) + "-+"
    lines = [
        border,
        "| " + " | ".join(str(h).ljust(widths[i]) for i, h in enumerate(headers)) + " |",
        border,
    ]
    if not rows:
        total_width = sum(widths) + 3 * (len(headers) - 1)
        lines.append("| " + "(0 rows)".ljust(total_width) + " |")
    else:
        for row in rows:
            lines.append(
                "| " + " | ".join(str(v).ljust(widths[i]) for i, v in enumerate(row)) + " |"
            )
    lines.append(border)
    return "\n".join(lines)


def run_and_format_suite(conn: sqlite3.Connection, queries: list[str], inner_q3: str) -> list[str]:
    labels = [
        "[Query 1: Teachers taking 'Maths']",
        "[Query 2: Class and Section where 'French' is taught]",
        "[Query 3: Student count per class in '2019-2020' (LEFT JOIN, includes zero counts)]",
        "[Query 4: Teacher(s) taking maximum number of subjects (tie-safe)]",
    ]
    blocks = []
    for label, sql in zip(labels, queries):
        cur = conn.execute(sql)
        headers = [col[0] for col in cur.description]
        rows = cur.fetchall()
        blocks.append(f"{label} ({len(rows)} row(s))\n{format_table(headers, rows)}")

    cur_inner = conn.execute(inner_q3)
    inner_headers = [col[0] for col in cur_inner.description]
    inner_rows = cur_inner.fetchall()
    blocks.append(
        f"[Query 3 Variant: INNER JOIN non-zero-only classes in '2019-2020'] ({len(inner_rows)} row(s))\n"
        f"{format_table(inner_headers, inner_rows)}"
    )
    return blocks


def main() -> None:
    queries = extract_main_queries(QUERIES_SQL)
    inner_q3 = extract_inner_join_variant(QUERIES_SQL)
    assert len(queries) == 4, f"Expected 4 queries, found {len(queries)}"

    output_lines = [
        "=" * 80,
        "IndiaSkills 2025 State Competition - Module 3 SQL Database Validation Results",
        f"SQLite Version: {sqlite3.sqlite_version}",
        "=" * 80,
        "",
        "SECTION 1A: PDF PAGE 8 RAW DATA ANOMALY CHECK (PRAGMA foreign_keys = ON)",
        "-" * 80,
    ]

    ddl_only = SEED_SQL.split("-- 2. PDF PAGE 8 SAMPLE DATA")[0]
    base_non_eval = """
    INSERT INTO STUDENT (Student_ID, Student_Name, Father_Name, Contact_Email) VALUES
        (1001, 'Kiran',  NULL, NULL),
        (1002, 'Hari',   NULL, NULL),
        (1003, 'Binu',   NULL, NULL),
        (1004, 'Shilpa', NULL, NULL);
    INSERT INTO CLASS (Class_ID, Class_Std, Section) VALUES
        (3001, 'First',  'A'),
        (3002, 'First',  'B'),
        (3003, 'Second', 'A'),
        (3004, 'Second', 'B'),
        (3005, 'Third',  'A');
    INSERT INTO TEACHER (Teacher_ID, Teacher_Name, Qualification, Salary, DOB, DOJ) VALUES
        (4001, 'Meenu S',  'B Sc',  50000.00, NULL, NULL),
        (4002, 'Ram Naik', 'B Sc',  50000.00, NULL, NULL),
        (4003, 'Jai R',    'M Phl', 60000.00, NULL, NULL);
    INSERT INTO SUBJECT (Subject_ID, Subject_Name, Class_IDFK, Teacher_IDFK) VALUES
        (2001, 'Maths',   3001, 4001),
        (2002, 'Science', 3001, 4002),
        (2003, 'Science', 3002, 4003);
    """
    raw_eval = """
    INSERT INTO EVALUATION (
        EvaluationRecord_ID, Student_IDFK, Class_IDFK, Teacher_IDFK,
        Exam_Date, Max_Marks, Marks_Obtained, Result_Percent, Academic_Year, Grade
    ) VALUES
        (100000001, 2001, 3001, 2001, NULL, NULL, NULL, NULL, '2019-2020', 'A'),
        (100000002, 2001, 3001, 2002, NULL, NULL, NULL, NULL, '2019-2020', 'A Plus'),
        (100000003, 2002, 3002, 2002, NULL, NULL, NULL, NULL, '2019-2020', 'A'),
        (100000004, 2003, 3003, 2003, NULL, NULL, NULL, NULL, '2018-2019', 'B'),
        (100000005, 2003, 3003, 2001, NULL, NULL, NULL, NULL, '2018-2019', 'C'),
        (100000006, 2004, 3001, 2002, NULL, NULL, NULL, NULL, '2018-2019', 'C');
    """

    conn_1a = sqlite3.connect(":memory:")
    conn_1a.execute("PRAGMA foreign_keys = ON;")
    conn_1a.executescript(ddl_only)
    conn_1a.executescript(base_non_eval)
    try:
        conn_1a.executescript(raw_eval)
        raise AssertionError("Expected FOREIGN KEY constraint failed on raw PDF Page 8 rows")
    except sqlite3.IntegrityError as exc:
        output_lines.append(
            f"Confirmed expected FK rejection on raw PDF Page 8 EVALUATION rows: {exc}"
        )
        output_lines.append(
            "Reason: Page 8 prints StudentIDFK = 2001..2004 (instead of 1001..1004) and"
        )
        output_lines.append(
            "TeacherIDFK = 2001..2003 (Subject IDs instead of Teacher IDs 4001..4003)."
        )

    output_lines += [
        "",
        "SECTION 1B: RAW PDF PAGE 8 ROWS (PRAGMA foreign_keys = OFF FOR EVALUATION)",
        "-" * 80,
    ]
    conn_1b = sqlite3.connect(":memory:")
    conn_1b.executescript(ddl_only)
    conn_1b.execute("PRAGMA foreign_keys = OFF;")
    conn_1b.executescript(base_non_eval)
    conn_1b.executescript(raw_eval)
    output_lines.append("\n\n".join(run_and_format_suite(conn_1b, queries, inner_q3)))

    output_lines += [
        "",
        "SECTION 2: FK-CONSISTENT PDF PAGE 8 SAMPLE DATA (PRAGMA foreign_keys = ON)",
        "-" * 80,
    ]
    conn_2 = sqlite3.connect(":memory:")
    conn_2.execute("PRAGMA foreign_keys = ON;")
    conn_2.executescript(SEED_SQL)
    assert conn_2.execute(queries[0]).fetchall() == [(4001, "Meenu S")]
    assert conn_2.execute(queries[1]).fetchall() == []
    assert conn_2.execute(queries[2]).fetchall() == [
        ("First", "A", 1),
        ("First", "B", 1),
        ("Second", "A", 0),
        ("Second", "B", 0),
        ("Third", "A", 0),
    ]
    assert conn_2.execute(queries[3]).fetchall() == [
        ("Jai R", 1),
        ("Meenu S", 1),
        ("Ram Naik", 1),
    ]
    assert conn_2.execute(inner_q3).fetchall() == [
        ("First", "A", 1),
        ("First", "B", 1),
    ]
    output_lines.append("\n\n".join(run_and_format_suite(conn_2, queries, inner_q3)))

    output_lines += [
        "",
        "SECTION 3: EXTENDED VALIDATION DATASET (PRAGMA foreign_keys = ON)",
        "Adds Subject 2004 ('French', Class 3003 Second A, Teacher 4001 Meenu S)",
        "and Subject 2005 ('History', Class 3004 Second B, Teacher 4002 Ram Naik)",
        "to validate non-empty 'French' results and a multi-subject tie (2 vs 1).",
        "-" * 80,
    ]
    ext_match = re.search(
        r"-- \[EXTENDED_DATASET_START\](.*?)-- \[EXTENDED_DATASET_END\]",
        SEED_SQL,
        flags=re.DOTALL,
    )
    if not ext_match:
        raise ValueError("Missing extended dataset block in schema_and_seed.sql")
    ext_sql = "\n".join(
        line[3:] if line.startswith("-- ") else line
        for line in ext_match.group(1).splitlines()
    )
    conn_2.executescript(ext_sql)
    assert conn_2.execute(queries[0]).fetchall() == [(4001, "Meenu S")]
    assert conn_2.execute(queries[1]).fetchall() == [("Second", "A")]
    assert conn_2.execute(queries[2]).fetchall() == [
        ("First", "A", 1),
        ("First", "B", 1),
        ("Second", "A", 0),
        ("Second", "B", 0),
        ("Third", "A", 0),
    ]
    assert conn_2.execute(queries[3]).fetchall() == [
        ("Meenu S", 2),
        ("Ram Naik", 2),
    ]
    output_lines.append("\n\n".join(run_and_format_suite(conn_2, queries, inner_q3)))

    output_lines += [
        "",
        "=" * 80,
        "VALIDATION SUMMARY: ALL ASSERTIONS PASSED (0 SQL ERRORS)",
        "=" * 80,
    ]

    print("\n".join(output_lines))


if __name__ == "__main__":
    main()
```

---

## 4. Execution and Verified Run Evidence

You can verify the deliverable SQL directly from PowerShell inside `State_Competition_XX_Deliverables\XX_Module_3\` using Python `sqlite3` `3.50.4`:

```powershell
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_3"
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

Observed output from that command:

```text
Q1: [(4001, 'Meenu S')]
Q2: []
Q3: [('First', 'A', 1), ('First', 'B', 1), ('Second', 'A', 0), ('Second', 'B', 0), ('Third', 'A', 0)]
Q4: [('Jai R', 1), ('Meenu S', 1), ('Ram Naik', 1)]
```

Running the full validation runner script (`validate_sql.py`) against `schema_and_seed.sql` and `school_management_queries.sql` reproduces all 148 lines of `State_Competition_XX_Deliverables\XX_Module_3\validation_results.txt` with zero differences and zero SQL errors:

```text
================================================================================
IndiaSkills 2025 State Competition - Module 3 SQL Database Validation Results
SQLite Version: 3.50.4
================================================================================

SECTION 1A: PDF PAGE 8 RAW DATA ANOMALY CHECK (PRAGMA foreign_keys = ON)
--------------------------------------------------------------------------------
Confirmed expected FK rejection on raw PDF Page 8 EVALUATION rows: FOREIGN KEY constraint failed
Reason: Page 8 prints StudentIDFK = 2001..2004 (instead of 1001..1004) and
TeacherIDFK = 2001..2003 (Subject IDs instead of Teacher IDs 4001..4003).

SECTION 1B: RAW PDF PAGE 8 ROWS (PRAGMA foreign_keys = OFF FOR EVALUATION)
--------------------------------------------------------------------------------
[Query 1: Teachers taking 'Maths'] (1 row(s))
+------------+--------------+
| Teacher_ID | Teacher_Name |
+------------+--------------+
| 4001       | Meenu S      |
+------------+--------------+

[Query 2: Class and Section where 'French' is taught] (0 row(s))
+-----------+---------+
| Class_Std | Section |
+-----------+---------+
| (0 rows)            |
+-----------+---------+

[Query 3: Student count per class in '2019-2020' (LEFT JOIN, includes zero counts)] (5 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
| Second    | A       | 0             |
| Second    | B       | 0             |
| Third     | A       | 0             |
+-----------+---------+---------------+

[Query 4: Teacher(s) taking maximum number of subjects (tie-safe)] (3 row(s))
+--------------+---------------+
| Teacher_Name | Subject_Count |
+--------------+---------------+
| Jai R        | 1             |
| Meenu S      | 1             |
| Ram Naik     | 1             |
+--------------+---------------+

[Query 3 Variant: INNER JOIN non-zero-only classes in '2019-2020'] (2 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
+-----------+---------+---------------+

SECTION 2: FK-CONSISTENT PDF PAGE 8 SAMPLE DATA (PRAGMA foreign_keys = ON)
--------------------------------------------------------------------------------
[Query 1: Teachers taking 'Maths'] (1 row(s))
+------------+--------------+
| Teacher_ID | Teacher_Name |
+------------+--------------+
| 4001       | Meenu S      |
+------------+--------------+

[Query 2: Class and Section where 'French' is taught] (0 row(s))
+-----------+---------+
| Class_Std | Section |
+-----------+---------+
| (0 rows)            |
+-----------+---------+

[Query 3: Student count per class in '2019-2020' (LEFT JOIN, includes zero counts)] (5 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
| Second    | A       | 0             |
| Second    | B       | 0             |
| Third     | A       | 0             |
+-----------+---------+---------------+

[Query 4: Teacher(s) taking maximum number of subjects (tie-safe)] (3 row(s))
+--------------+---------------+
| Teacher_Name | Subject_Count |
+--------------+---------------+
| Jai R        | 1             |
| Meenu S      | 1             |
| Ram Naik     | 1             |
+--------------+---------------+

[Query 3 Variant: INNER JOIN non-zero-only classes in '2019-2020'] (2 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
+-----------+---------+---------------+

SECTION 3: EXTENDED VALIDATION DATASET (PRAGMA foreign_keys = ON)
Adds Subject 2004 ('French', Class 3003 Second A, Teacher 4001 Meenu S)
and Subject 2005 ('History', Class 3004 Second B, Teacher 4002 Ram Naik)
to validate non-empty 'French' results and a multi-subject tie (2 vs 1).
--------------------------------------------------------------------------------
[Query 1: Teachers taking 'Maths'] (1 row(s))
+------------+--------------+
| Teacher_ID | Teacher_Name |
+------------+--------------+
| 4001       | Meenu S      |
+------------+--------------+

[Query 2: Class and Section where 'French' is taught] (1 row(s))
+-----------+---------+
| Class_Std | Section |
+-----------+---------+
| Second    | A       |
+-----------+---------+

[Query 3: Student count per class in '2019-2020' (LEFT JOIN, includes zero counts)] (5 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
| Second    | A       | 0             |
| Second    | B       | 0             |
| Third     | A       | 0             |
+-----------+---------+---------------+

[Query 4: Teacher(s) taking maximum number of subjects (tie-safe)] (2 row(s))
+--------------+---------------+
| Teacher_Name | Subject_Count |
+--------------+---------------+
| Meenu S      | 2             |
| Ram Naik     | 2             |
+--------------+---------------+

[Query 3 Variant: INNER JOIN non-zero-only classes in '2019-2020'] (2 row(s))
+-----------+---------+---------------+
| Class_Std | Section | Student_Count |
+-----------+---------+---------------+
| First     | A       | 1             |
| First     | B       | 1             |
+-----------+---------+---------------+

================================================================================
VALIDATION SUMMARY: ALL ASSERTIONS PASSED (0 SQL ERRORS)
================================================================================
```

---

## 5. Competition Adaptation Playbook

When a competition prompt supplies a different domain database (hospital, inventory, library, banking, or e-commerce) or requires a different SQL engine, apply the checklist, mapping table, and adaptation patterns below.

### 5.1 Pre-Submission SQL Checklist

1. Confirm every `CREATE TABLE` column name, type, primary key, and foreign key matches the specification exactly.
2. Verify foreign keys are turned on (`PRAGMA foreign_keys = ON;` in SQLite; native in MySQL InnoDB, PostgreSQL, SQL Server, and Oracle) and test inserting the sample rows in parent-before-child order.
3. Audit sample rows for swapped IDs or oversized values such as `'A Plus'` inside `CHAR(2)`, and document any discrepancy in `README.md` and SQL comments.
4. Check every `SELECT` query for duplicate rows when joining one-to-many tables; add `DISTINCT` or `COUNT(DISTINCT ...)` when a parent entity can match multiple child rows.
5. Verify every `LEFT JOIN` filter on the nullable child table sits inside the `ON` clause rather than the `WHERE` clause whenever zero-count parent rows must remain visible.
6. Confirm extreme-value queries (`maximum` / `minimum`) return all tied winners instead of truncating with `LIMIT 1` or `TOP 1`.
7. Save clean `.sql` files with reproducible `validation_results.txt` output and no leftover temporary `.db` artifacts unless requested.

### 5.2 Schema-to-Query Mapping Table

| Requirement Pattern | Primary Table(s) | Join Type and Key | Filter and Aggregation Pattern | Edge Case Guard |
|---|---|---|---|---|
| Find parent entity matching child attribute (Q1: Maths teachers) | `TEACHER`, `SUBJECT` | `INNER JOIN` on `Teacher_IDFK = Teacher_ID` | `WHERE s.Subject_Name = 'Maths'` with `SELECT DISTINCT` | Prevents duplicate teacher names when teaching Maths in two classes |
| Find location/container for item (Q2: Classes teaching French) | `CLASS`, `SUBJECT` | `INNER JOIN` on `Class_IDFK = Class_ID` | `WHERE s.Subject_Name = 'French'` with `SELECT DISTINCT` | Avoids duplicate `(Class_Std, Section)` pairs and returns empty set cleanly |
| Count distinct entities per group including zero groups (Q3: Student count per class) | `CLASS`, `EVALUATION` | `LEFT JOIN` on `Class_IDFK = Class_ID AND Academic_Year = '2019-2020'` | `GROUP BY c.Class_ID, c.Class_Std, c.Section` with `COUNT(DISTINCT e.Student_IDFK)` | Preserves zero-count classes and avoids double-counting multi-subject students |
| Find entity with global maximum count (Q4: Top subject count teacher) | `TEACHER`, `SUBJECT` | `INNER JOIN` on `Teacher_IDFK = Teacher_ID` | `GROUP BY t.Teacher_ID, t.Teacher_Name HAVING COUNT(s.Subject_ID) = (SELECT MAX(...))` | Preserves all tied teachers without `LIMIT 1` or dialect-specific syntax |

### 5.3 Dialect Differences Across SQL Engines

| Feature | SQLite 3 | MySQL 8+ | PostgreSQL | SQL Server / Oracle |
|---|---|---|---|---|
| Auto-generated surrogate PK | `INTEGER PRIMARY KEY AUTOINCREMENT` | `INT AUTO_INCREMENT PRIMARY KEY` | `SERIAL PRIMARY KEY` or `INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY` | SQL Server: `INT IDENTITY(1,1) PRIMARY KEY`; Oracle 12c+: `NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY` |
| Date literals | `'2019-07-15'` (`TEXT` ISO-8601) | `'2019-07-15'` (`DATE`) | `DATE '2019-07-15'` or `'2019-07-15'` | SQL Server: `'2019-07-15'`; Oracle: `DATE '2019-07-15'` or `TO_DATE('2019-07-15', 'YYYY-MM-DD')` |
| Strict string truncation | Dynamic typing allows `'A Plus'` in `CHAR(2)` | Strict mode rejects `'A Plus'` in `CHAR(2)`; widen to `VARCHAR(10)` | Rejects `'A Plus'` in `CHAR(2)`; widen to `VARCHAR(10)` | SQL Server / Oracle reject `'A Plus'` in `CHAR(2)`; widen to `VARCHAR(10)` / `VARCHAR2(10)` |
| Top-N without tie loss | Subquery `HAVING COUNT = (SELECT MAX(...))` or `RANK() OVER (...)` | `HAVING COUNT = (SELECT MAX(...))` or `RANK() OVER (...)` | `HAVING COUNT = (SELECT MAX(...))` or `FETCH FIRST 1 ROWS WITH TIES` | SQL Server: `TOP 1 WITH TIES`; Oracle 12c+: `FETCH FIRST 1 ROWS WITH TIES` |
| Enable FK enforcement | `PRAGMA foreign_keys = ON;` per connection | Enabled by default on InnoDB tables | Enabled by default | Enabled by default |

Using the `RANK()` window function provides a clean alternative to the nested `HAVING COUNT = (SELECT MAX(...))` pattern across SQLite 3.25+, MySQL 8+, PostgreSQL, SQL Server, and Oracle:

```sql
WITH teacher_counts AS (
    SELECT
        t.Teacher_ID,
        t.Teacher_Name,
        COUNT(s.Subject_ID) AS Subject_Count,
        RANK() OVER (ORDER BY COUNT(s.Subject_ID) DESC) AS rnk
    FROM TEACHER t
    INNER JOIN SUBJECT s
        ON s.Teacher_IDFK = t.Teacher_ID
    GROUP BY t.Teacher_ID, t.Teacher_Name
)
SELECT Teacher_Name, Subject_Count
FROM teacher_counts
WHERE rnk = 1
ORDER BY Teacher_Name;
```

### 5.4 Adapting `1:N` Schemas to `M:N` Junction Tables

In the School Management schema, each `SUBJECT` row points to one `CLASS` and one `TEACHER` (`1:N`). If a competition problem models a true many-to-many relationship, such as `TEACHER_SUBJECT(Teacher_IDFK, Subject_IDFK)` or `STUDENT_COURSE(Student_IDFK, Course_IDFK)`, add an extra `INNER JOIN` through the junction table before filtering:

```sql
SELECT DISTINCT
    t.Teacher_ID,
    t.Teacher_Name
FROM TEACHER t
INNER JOIN TEACHER_SUBJECT ts
    ON ts.Teacher_IDFK = t.Teacher_ID
INNER JOIN SUBJECT s
    ON s.Subject_ID = ts.Subject_IDFK
WHERE s.Subject_Name = 'Maths'
ORDER BY t.Teacher_Name;
```

Always aggregate or deduplicate against the driving entity's primary key (`t.Teacher_ID`, `c.Class_ID`) rather than its display name (`t.Teacher_Name`), because two different people or records can share a name.

### 5.5 Nullable `LEFT JOIN` Filtering in `ON` vs `WHERE`

When counting child rows per parent group, placing a child-table condition in `WHERE` turns a `LEFT JOIN` into an `INNER JOIN` because unmatched parent rows have `NULL` child columns, which fail `WHERE e.Academic_Year = '2019-2020'`.

```sql
-- Correct: keeps classes with 0 matching evaluations
SELECT
    c.Class_Std,
    c.Section,
    COUNT(DISTINCT e.Student_IDFK) AS Student_Count
FROM CLASS c
LEFT JOIN EVALUATION e
    ON e.Class_IDFK = c.Class_ID
   AND e.Academic_Year = '2019-2020'
GROUP BY c.Class_ID, c.Class_Std, c.Section;
```

### 5.6 Choosing `COUNT(*)`, `COUNT(col)`, or `COUNT(DISTINCT col)`

Choose the aggregation form deliberately:

1. `COUNT(*)` counts rows, including `LEFT JOIN` rows where all child columns are `NULL`. Running `COUNT(*)` in Query 3 would wrongly report `1` instead of `0` for `Second A`, `Second B`, and `Third A`.
2. `COUNT(e.Student_IDFK)` ignores `NULL` values (returning `0` for unmatched classes) but counts every matching evaluation row, so a student with two subject exams in `First A` (`100000001` and `100000002`) would report `2` instead of `1`.
3. `COUNT(DISTINCT e.Student_IDFK)` ignores `NULL` values and collapses repeated evaluations for the same student within the class and academic year, returning the exact distinct student count.

### 5.7 Auditing Sample Data for Foreign-Key and Type Anomalies

Printed competition PDFs sometimes contain manual copy-paste errors in sample Excel screenshots. Whenever you load sample rows from a test brief:

1. Turn foreign keys on first (`PRAGMA foreign_keys = ON;`).
2. Compare every `*IDFK` column value in child tables against the actual PK ranges in parent tables (`1001..1004` vs `2001..2004` vs `4001..4003`) before debugging your `JOIN` clauses.
3. Check column widths against the longest sample string (`'A Plus'` vs `CHAR(2)`).
4. Test with both the corrected FK-consistent seed and a small synthetic extension whenever a sample table lacks rows for a queried filter (`'French'`) or creates a flat tie (`1, 1, 1`).
