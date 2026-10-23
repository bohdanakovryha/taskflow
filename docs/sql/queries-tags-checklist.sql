-- SQL practice for TaskFlow (TF-10): many-to-many, one-to-many, aggregates, transactions.
-- Run in psql:  docker exec -it taskflow-postgres psql -U taskflow
-- Insert the data from queries.sql (part 1) first.

-- 1. Tags and links
INSERT INTO tag (name) VALUES ('java'), ('spring'), ('sql'), ('docs');

INSERT INTO task_tag (task_id, tag_id)
SELECT t.id, g.id FROM task t, tag g
WHERE (t.title LIKE '%generic%' AND g.name = 'java')
   OR (t.title LIKE 'Spring%'    AND g.name IN ('spring', 'docs'))
   OR (t.title LIKE 'REST%'      AND g.name = 'spring')
   OR (t.title LIKE 'Indexes%'   AND g.name IN ('sql', 'docs'));

-- 2. Checklist for one task
INSERT INTO checklist_item (task_id, content, done, sort_order)
SELECT id, 'Write controller', TRUE, 0 FROM task WHERE title = 'REST controller'
UNION ALL
SELECT id, 'Write DTOs', FALSE, 1 FROM task WHERE title = 'REST controller'
UNION ALL
SELECT id, 'Test with Postman', FALSE, 2 FROM task WHERE title = 'REST controller';

-- 3. Tags used more than once (many-to-many JOIN + GROUP BY + HAVING)
SELECT g.name, COUNT(*) AS tasks
FROM tag g
JOIN task_tag tt ON tt.tag_id = g.id
GROUP BY g.name
HAVING COUNT(*) > 1
ORDER BY tasks DESC;

-- 4. Tasks with all their tags in one row
SELECT t.title, STRING_AGG(g.name, ', ' ORDER BY g.name) AS tags
FROM task t
LEFT JOIN task_tag tt ON tt.task_id = t.id
LEFT JOIN tag g ON g.id = tt.tag_id
GROUP BY t.id, t.title
ORDER BY t.title;

-- 5. Checklist progress per task (one-to-many + aggregate)
SELECT t.title,
       COUNT(c.id)                                   AS items,
       ROUND(AVG(CASE WHEN c.done THEN 100.0 ELSE 0 END), 0) AS percent_done
FROM task t
JOIN checklist_item c ON c.task_id = t.id
GROUP BY t.id, t.title;

-- 6. ON DELETE CASCADE: deleting a task deletes its checklist and tag links, but not the tags
BEGIN;
DELETE FROM task WHERE title = 'REST controller';
SELECT COUNT(*) FROM checklist_item;   -- 0
SELECT COUNT(*) FROM tag;              -- still 4
ROLLBACK;

-- 7. "Complete a task" as one transaction: either both updates happen or none
BEGIN;
UPDATE checklist_item SET done = TRUE
WHERE task_id = (SELECT id FROM task WHERE title = 'REST controller');
UPDATE task SET status = 'DONE' WHERE title = 'REST controller';
COMMIT;

-- 8. Isolation (READ COMMITTED, the PostgreSQL default). Open a second psql window.
--    Window 1:  BEGIN; UPDATE task SET priority = 'LOW' WHERE title = 'Stream statistics';
--    Window 2:  SELECT priority FROM task WHERE title = 'Stream statistics';   -- still the old value
--    Window 1:  COMMIT;
--    Window 2:  run the SELECT again                                           -- now LOW
--    Uncommitted changes of one transaction are never visible to another one (no dirty reads).

-- 9. Clean up the practice data
DELETE FROM task_tag;
DELETE FROM checklist_item;
DELETE FROM tag;
DELETE FROM task;
DELETE FROM skill;
