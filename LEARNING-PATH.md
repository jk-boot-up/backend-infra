# Learning path

Where to start, and what to open next. Every project stands on its own, so you can leave the path whenever something else looks more interesting.

For each project, watch the animated story first. Then run the program, read what it prints, and look at the code last.

## The first week

You have written a little Java, and everything else here is new. These six give you the parts that almost every backend has.

- [REST](communication/rest/): how an app asks a server for something
- [PostgreSQL](databases/postgres/): where data lives, and why a job is never left half done
- [Docker](containers/docker/): how all the servers in the next projects get onto your computer
- [Redis](caching/redis/): why a fast copy next to the database helps
- [RabbitMQ](messaging/rabbitmq/): how to hand over work without waiting for it
- [Nginx](api-gateways/nginx/): what stands at the front door

## A service that does not fall over

Networks fail, servers stop, and people press the button twice. This is how a program stays correct and useful anyway.

- [Idempotency](concepts/idempotency/): the same request twice, one effect
- [Resilience4j](resilience/resilience4j/): what to do while another service is broken
- [Rate limiting](concepts/rate-limiting/): protection against a rush
- [Caching patterns](concepts/caching-patterns/): keeping the fast copy honest
- [k6](load-testing/k6/): finding the limit before the visitors do

## Data that keeps growing

What happens when one database server is no longer enough.

- [Flyway](database-tools/flyway/): changing the tables without losing anything
- [PgBouncer](database-tools/pgbouncer/): many programs, few connections
- [Replication](concepts/replication/): full copies, so that nothing is lost
- [Sharding](concepts/sharding/): dividing what is too large for one server
- [Consistent hashing](concepts/consistent-hashing/): adding a server without moving everything
- [CockroachDB](databases/cockroachdb/): a database that does all of this by itself
- [MongoDB](databases/mongodb/) and [Cassandra](databases/cassandra/): when tables with fixed columns do not fit

## Many services that work together

Each service has its own database, and still a job has to be finished as a whole.

- [gRPC](communication/grpc/): a strict contract between services
- [Kafka](messaging/kafka/): events that many can read, again and again
- [Outbox](concepts/outbox/): saving a change and telling others about it, both or neither
- [Saga](concepts/saga/): undoing the first steps when a later one fails
- [Temporal](workflows/temporal/): long jobs that survive a crash
- [Debezium](stream-processing/debezium/): listening to a database that nobody dares to change
- [Kafka Streams](stream-processing/kafka-streams/): answers that are always up to date

## Running it for real

From one container on your computer to a system that repairs itself, and lets you see what it is doing.

- [Docker Compose](containers/docker-compose/): several containers that belong together
- [Kubernetes](containers/kubernetes/): saying what you want, and letting it be repaired
- [Helm](containers/helm/): one recipe, many places
- [Jenkins](delivery/jenkins/): the same steps for every change
- [Argo CD](delivery/argo-cd/): what runs is what is written in git
- [OpenTofu](delivery/opentofu/): servers from a written plan
- [Prometheus](observability/prometheus/) and [Grafana](observability/grafana/): numbers, alarms and one screen for everybody
- [OpenTelemetry](observability/opentelemetry/) and [Jaeger](observability/jaeger/): where the time went

## Keeping it safe

- [Keycloak](security/keycloak/): one reception desk for every program
- [Vault](security/vault/): keys that stop working by themselves
- [Kong](api-gateways/kong/): checking visitors before they come in

## Search, and finding what is similar

- [Elasticsearch](search/elasticsearch/): text, the way people type it
- [pgvector](vector-databases/pgvector/): "what is like this?", next to your ordinary tables
- [Qdrant](vector-databases/qdrant/): the same question, with conditions, in a database made for it
- [Weaviate](vector-databases/weaviate/): meaning and exact words together

## Choosing between two that look alike

Watch both stories, one after the other. The READMEs say when to take which.

- [Redis](caching/redis/) or [Memcached](caching/memcached/)
- [Caffeine](caching/caffeine/) or [Ehcache](caching/ehcache/)
- [Kafka](messaging/kafka/) or [RabbitMQ](messaging/rabbitmq/)
- [PostgreSQL](databases/postgres/) or [MySQL](databases/mysql/)
- [REST](communication/rest/) or [GraphQL](communication/graphql/)
- [Flyway](database-tools/flyway/) or [Liquibase](database-tools/liquibase/)
- [Quartz](workflows/quartz/) or [Temporal](workflows/temporal/)
