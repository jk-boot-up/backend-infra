# Database tools

Helpers that stand next to a database.

- [Flyway](flyway/): Flyway changes a database step by step, with numbered notes, and remembers which ones have been carried out.
- [Liquibase](liquibase/): Liquibase keeps the changes to a database in one list that works for many kinds of databases, and knows the way back.
- [HikariCP](hikaricp/): HikariCP keeps a few database connections ready inside a Java program and lends them out, because making a new one takes longer than most questions.
- [PgBouncer](pgbouncer/): PgBouncer lets many programs share a few PostgreSQL connections.
