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
