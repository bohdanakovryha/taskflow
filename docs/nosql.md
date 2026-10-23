# NoSQL storage types and TaskFlow

Relational databases store data in tables with a fixed schema and support JOINs and ACID transactions.
NoSQL databases give up some of that in exchange for a flexible schema, simple horizontal scaling
or very fast access to one kind of data.

## Main types

| Type | Examples | Data model | Typical use cases | Could it fit TaskFlow? |
|---|---|---|---|---|
| Key-value | Redis, Amazon DynamoDB | A key maps to a value; the value is opaque or a simple structure (string, list, hash) | Cache, user sessions, counters, rate limiting, queues | Cache for `GET /api/reports/skills-progress`, which is read often and changes rarely |
| Document | MongoDB, Couchbase | JSON-like documents; each document can have its own fields; nested objects instead of JOINs | Catalogs, content management, event logs, data with a changing shape | Activity log: who changed what in a task and when; every event type has different fields |
| Wide-column | Apache Cassandra, HBase | Rows grouped in partitions; columns can differ between rows | Time series, IoT, huge write-heavy workloads spread over many servers | No: the data volume is far too small |
| Graph | Neo4j, Amazon Neptune | Nodes and relationships with properties | Social networks, recommendations, fraud detection, dependency analysis | Task dependencies if the graph became large and needed queries like "everything blocked by this task" |

## Why TaskFlow uses PostgreSQL as the main storage

- The data is strongly related: skills → tasks → checklist items, tasks ↔ tags. Relations and foreign keys
  keep it consistent; JOINs answer questions like "progress per skill" in one query.
- Completing a task changes several rows at once (checklist items and the task status);
  ACID transactions guarantee that either all changes are saved or none.
- The schema is stable and known in advance, and the data volume is small.

## Trade-offs to remember

| | Relational (PostgreSQL) | NoSQL |
|---|---|---|
| Schema | Fixed, changed through migrations | Flexible, can differ between records |
| Relations | Foreign keys and JOINs | Usually denormalized (data is duplicated or nested) |
| Transactions | Full ACID across many tables | Often limited to one document or key |
| Scaling | Mostly vertical; horizontal needs extra tools | Designed for horizontal scaling (sharding) |
| Consistency | Strong by default | Often eventual consistency for higher availability (CAP theorem) |

## Sources

- MongoDB: Introduction — https://www.mongodb.com/docs/manual/introduction/
- Redis: Data types — https://redis.io/docs/latest/develop/data-types/
- AWS: What is NoSQL? — https://aws.amazon.com/nosql/
