-- Demo data for the "dev" profile: TaskFlow tracks its own learning plan.
-- "R__" means a repeatable Flyway migration: it runs again whenever this file changes,
-- so it starts by removing all data. Do not use it in production.

TRUNCATE task_tag, checklist_item, task, tag, skill RESTART IDENTITY CASCADE;

INSERT INTO skill (name, description) VALUES
    ('Java Core',                    'OOP, collections, exceptions, generics, streams'),
    ('Data Structures & Algorithms', 'List, Set, Map, Queue, sorting, searching'),
    ('Design',                       'SOLID principles and design patterns'),
    ('Databases',                    'SQL, indexes, transactions, NoSQL'),
    ('Spring Boot',                  'DI, REST, data access, validation, configuration'),
    ('Testing',                      'JUnit 5, Mockito, coverage'),
    ('Git',                          'Branches, pull requests, merge conflicts'),
    ('Jira',                         'Issue lifecycle, workflows, sprints');

INSERT INTO task (title, type, status, priority, due_date, estimate_hours, skill_id) VALUES
    ('Inheritance, encapsulation and polymorphism in the domain model', 'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-14', 6, (SELECT id FROM skill WHERE name = 'Java Core')),
    ('Generics, exceptions and Stream API',                             'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-16', 6, (SELECT id FROM skill WHERE name = 'Java Core')),
    ('Read Java documentation: generics, collections, streams',         'STUDY',   'DONE', 'MEDIUM',   DATE '2026-10-16', 4, (SELECT id FROM skill WHERE name = 'Java Core')),
    ('Kanban board, priority queue, tag index, undo',                   'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-20', 5, (SELECT id FROM skill WHERE name = 'Data Structures & Algorithms')),
    ('Merge sort, binary search, topological sort',                     'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-21', 5, (SELECT id FROM skill WHERE name = 'Data Structures & Algorithms')),
    ('Document data structures and algorithms',                         'PRACTICE','DONE', 'MEDIUM',   DATE '2026-10-21', 2, (SELECT id FROM skill WHERE name = 'Data Structures & Algorithms')),
    ('Builder, Factory, Strategy, Singleton, Command',                  'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-22', 6, (SELECT id FROM skill WHERE name = 'Design')),
    ('Read Clean Code ch. 1-3, 10 and Head First ch. 1, 4, 5',          'STUDY',   'DONE', 'MEDIUM',   DATE '2026-10-22', 8, (SELECT id FROM skill WHERE name = 'Design')),
    ('Flyway migrations, indexes, foreign keys',                        'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-23', 5, (SELECT id FROM skill WHERE name = 'Databases')),
    ('Read about NoSQL storage types',                                  'STUDY',   'DONE', 'LOW',      DATE '2026-10-23', 2, (SELECT id FROM skill WHERE name = 'Databases')),
    ('JPA entities and relationships',                                  'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-26', 6, (SELECT id FROM skill WHERE name = 'Spring Boot')),
    ('REST CRUD, validation, exception handling',                       'PROJECT', 'DONE', 'CRITICAL', DATE '2026-10-27', 8, (SELECT id FROM skill WHERE name = 'Spring Boot')),
    ('Unit tests and JaCoCo coverage',                                  'PROJECT', 'DONE', 'HIGH',     DATE '2026-10-28', 6, (SELECT id FROM skill WHERE name = 'Testing')),
    ('Resolve a merge conflict',                                        'PRACTICE','DONE', 'MEDIUM',   DATE '2026-10-22', 1, (SELECT id FROM skill WHERE name = 'Git')),
    ('Five tickets through the full Jira lifecycle',                    'PRACTICE','DONE', 'MEDIUM',   DATE '2026-10-27', 2, (SELECT id FROM skill WHERE name = 'Jira')),
    ('Migrate TaskFlow to Spring Boot 4',                               'PROJECT', 'TODO', 'LOW',      NULL,              8, (SELECT id FROM skill WHERE name = 'Spring Boot'));

INSERT INTO tag (name) VALUES ('oop'), ('collections'), ('patterns'), ('sql'), ('rest'), ('tests'), ('docs');

INSERT INTO task_tag (task_id, tag_id)
SELECT t.id, g.id FROM task t JOIN tag g ON
       (g.name = 'oop'         AND t.title LIKE 'Inheritance%')
    OR (g.name = 'collections' AND t.title IN ('Kanban board, priority queue, tag index, undo', 'Generics, exceptions and Stream API'))
    OR (g.name = 'patterns'    AND t.title LIKE 'Builder%')
    OR (g.name = 'sql'         AND t.title LIKE 'Flyway%')
    OR (g.name = 'rest'        AND t.title LIKE 'REST%')
    OR (g.name = 'tests'       AND t.title LIKE 'Unit tests%')
    OR (g.name = 'docs'        AND t.type = 'STUDY');

INSERT INTO checklist_item (task_id, content, done, sort_order)
SELECT id, 'Entities with @ManyToOne, @ManyToMany, @OneToMany', TRUE, 0 FROM task WHERE title = 'JPA entities and relationships'
UNION ALL
SELECT id, 'Repositories with derived queries', TRUE, 1 FROM task WHERE title = 'JPA entities and relationships'
UNION ALL
SELECT id, '@DataJpaTest for relationships', TRUE, 2 FROM task WHERE title = 'JPA entities and relationships';
