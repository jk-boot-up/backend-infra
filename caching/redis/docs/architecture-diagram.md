# Redis — Architecture Diagram

The page looks in Redis first and goes to the database only when it must. Packers take orders from a stream.

![The shop with Redis](images/architecture-diagram.png)

Redis sits between the web pages and the slower parts. A second server follows it, and a file on disk brings the data back after a crash.
