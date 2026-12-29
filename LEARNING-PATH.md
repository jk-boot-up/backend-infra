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
- [Backpressure](concepts/backpressure/): when one side is always faster than the other
- [Rate limiting](concepts/rate-limiting/): protection against a rush
- [Caching patterns](concepts/caching-patterns/): keeping the fast copy honest
- [k6](load-testing/k6/): finding the limit before the visitors do
- [Toxiproxy](testing/toxiproxy/): practising with a bad network
- [WireMock](testing/wiremock/): practising with a bad answer

## Data that keeps growing

What happens when one database server is no longer enough.

- [Flyway](database-tools/flyway/): changing the tables without losing anything
- [HikariCP](database-tools/hikaricp/): a few connections, used again and again
- [PgBouncer](database-tools/pgbouncer/): many programs, few connections
- [Replication](concepts/replication/): full copies, so that nothing is lost
- [Sharding](concepts/sharding/): dividing what is too large for one server
- [Consistent hashing](concepts/consistent-hashing/): adding a server without moving everything
- [CockroachDB](databases/cockroachdb/): a database that does all of this by itself
- [MongoDB](databases/mongodb/) and [Cassandra](databases/cassandra/): when tables with fixed columns do not fit

## What happens inside a database

The questions that come up in every project, and in almost every interview.

- [Indexes](concepts/indexes/): three pages, and not two hundred
- [Transactions](concepts/transactions/): two people who change the same thing at the same moment
- [PostgreSQL](databases/postgres/): both of them in a real database

## Computers that have to agree

- [Load balancing](concepts/load-balancing/): who gets the next request
- [Consistency](concepts/consistency/): the right answer, or an answer at once
- [Leader election](concepts/leader-election/): one that decides, and never two
- [Distributed locks](concepts/distributed-locks/): one at a time, on many computers
- [ZooKeeper](coordination/zookeeper/) and [etcd](coordination/etcd/): tools that do this for you

## Many services that work together

Each service has its own database, and still a job has to be finished as a whole.

- [gRPC](communication/grpc/): a strict contract between services
- [Pact](testing/pact/): two teams that can change things without breaking each other
- [Kafka](messaging/kafka/): events that many can read, again and again
- [Avro and schemas](messaging/avro/): changing a message while old and new programs keep reading it
- [Dead letter queues](concepts/dead-letter-queues/): what to do with a message that nobody can handle
- [Outbox](concepts/outbox/): saving a change and telling others about it, both or neither
- [Saga](concepts/saga/): undoing the first steps when a later one fails
- [Temporal](workflows/temporal/): long jobs that survive a crash
- [Event sourcing and CQRS](concepts/event-sourcing/): keeping what happened, and not only the result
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
- [OpenFeature](delivery/openfeature/): delivering today, opening tomorrow
- [Prometheus](observability/prometheus/) and [Grafana](observability/grafana/): numbers, alarms and one screen for everybody
- [Alertmanager](observability/alertmanager/): one call for the right person
- [OpenTelemetry](observability/opentelemetry/) and [Jaeger](observability/jaeger/): where the time went

## Keeping it safe

- [Keycloak](security/keycloak/): one reception desk for every program
- [OAuth2 and OpenID Connect](security/oauth2/): letting a program in without giving it a password
- [JWT](security/jwt/): a pass that every service can check by itself
- [Mutual TLS](security/mutual-tls/): both sides show who they are
- [Vault](security/vault/): keys that stop working by themselves
- [Kong](api-gateways/kong/): checking visitors before they come in

## Search, and finding what is similar

- [Elasticsearch](search/elasticsearch/): text, the way people type it
- [pgvector](vector-databases/pgvector/): "what is like this?", next to your ordinary tables
- [Qdrant](vector-databases/qdrant/): the same question, with conditions, in a database made for it
- [Weaviate](vector-databases/weaviate/): meaning and exact words together

## Small devices

- [MQTT and Mosquitto](messaging/mosquitto/): short messages over a weak line
- [InfluxDB](databases/influxdb/) and [TimescaleDB](databases/timescaledb/): measurements that never stop
- [NATS](messaging/nats/): very small and very fast

## Choosing between two that look alike

Watch both stories, one after the other. The READMEs say when to take which.

- [Redis](caching/redis/) or [Memcached](caching/memcached/)
- [Caffeine](caching/caffeine/) or [Ehcache](caching/ehcache/)
- [Kafka](messaging/kafka/) or [RabbitMQ](messaging/rabbitmq/)
- [PostgreSQL](databases/postgres/) or [MySQL](databases/mysql/)
- [REST](communication/rest/) or [GraphQL](communication/graphql/)
- [Flyway](database-tools/flyway/) or [Liquibase](database-tools/liquibase/)
- [HikariCP](database-tools/hikaricp/) or [PgBouncer](database-tools/pgbouncer/): often both
- [Quartz](workflows/quartz/) or [Temporal](workflows/temporal/)
