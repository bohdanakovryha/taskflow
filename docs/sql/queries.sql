-- SQL practice for TaskFlow (TF-9).
-- Run in psql:  docker exec -it taskflow-postgres psql -U taskflow
-- The application must have been started once, so that Flyway has created the tables.

-- 1. Test data
INSERT INTO skill (name, description) VALUES
    ('Java Core', 'Collections, generics, streams'),
    ('Spring Boot', 'REST, JPA, testing'),
    ('Databases', 'SQL, indexes, transactions');

INSERT INTO task (title, type, status, priority, due_date, estimate_hours, skill_id) VALUES
    ('Read about generics',      'STUDY',    'DONE',        'MEDIUM',   CURRENT_DATE - 10, 2, 1),
    ('Generic repository',       'PROJECT',  'DONE',        'HIGH',     CURRENT_DATE - 7,  4, 1),
    ('Stream statistics',        'PROJECT',  'IN_PROGRESS', 'HIGH',     CURRENT_DATE - 1,  3, 1),
    ('Spring Boot docs: DI',     'STUDY',    'TODO',        'MEDIUM',   CURRENT_DATE + 3,  2, 2),
    ('REST controller',          'PRACTICE', 'TODO',        'CRITICAL', CURRENT_DATE + 5,  6, 2),
    ('Indexes in PostgreSQL',    'STUDY',    'IN_REVIEW',   'LOW',      CURRENT_DATE - 2,  1, 3);

-- 2. Number of tasks and done tasks per skill (LEFT JOIN keeps skills without tasks)
SELECT s.name,
       COUNT(t.id)                                        AS total,
       COUNT(t.id) FILTER (WHERE t.status = 'DONE')       AS done
FROM skill s
LEFT JOIN task t ON t.skill_id = s.id
GROUP BY s.id, s.name
ORDER BY s.name;

-- 3. Overdue tasks with the skill name
SELECT t.title, t.due_date, t.status, s.name AS skill
FROM task t
JOIN skill s ON s.id = t.skill_id
WHERE t.due_date < CURRENT_DATE
  AND t.status <> 'DONE'
ORDER BY t.due_date;

-- 4. Skills where every task is done (NOT EXISTS)
SELECT s.name
FROM skill s
WHERE EXISTS (SELECT 1 FROM task t WHERE t.skill_id = s.id)
  AND NOT EXISTS (SELECT 1 FROM task t WHERE t.skill_id = s.id AND t.status <> 'DONE');

-- 5. Index usage. On a small table PostgreSQL prefers a sequential scan,
--    so switch it off for the session to see the index being used.
EXPLAIN ANALYZE
SELECT * FROM task WHERE status = 'TODO' ORDER BY due_date;

SET enable_seqscan = off;
EXPLAIN ANALYZE
SELECT * FROM task WHERE status = 'TODO' ORDER BY due_date;   -- Index Scan using idx_task_status_due_date
SET enable_seqscan = on;

-- 6. Foreign key protection: a skill with tasks cannot be deleted
DELETE FROM skill WHERE name = 'Java Core';
-- ERROR: update or delete on table "skill" violates foreign key constraint ... on table "task"

-- 7. Transaction: changes are visible only inside it and disappear after ROLLBACK
BEGIN;
UPDATE task SET status = 'DONE' WHERE title = 'REST controller';
SELECT title, status FROM task WHERE title = 'REST controller';   -- DONE
ROLLBACK;
SELECT title, status FROM task WHERE title = 'REST controller';   -- TODO again

-- 8. Clean up the practice data before running the application tests or TF-16 seed data
DELETE FROM task;
DELETE FROM skill;
