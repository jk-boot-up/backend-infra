# backend-infra

Hands-on projects with databases, caches, message brokers and other backend infrastructure.

**Watch the stories in your browser: [jk-boot-up.github.io/backend-infra](https://jk-boot-up.github.io/backend-infra/)**

Not sure where to begin? Follow the [learning path](LEARNING-PATH.md).

Each entry links to its own folder. Some tools fit more than one type; each is listed under its most common use.

## How the projects are made

All of them follow the same rules, written down in [SPEC.md](SPEC.md).

## Memory

Everything here is made for a computer with 8 GB of memory. Gradle, the programs and the tests have small heaps, and every server in Docker has a firm limit. Run one project at a time.

## Animated stories

Every project has a story you can watch and listen to, on the [website](https://jk-boot-up.github.io/backend-infra/), or by opening `docs/animation.html` of a project in a browser. The narrator can be switched on and off, and there are light, medium and dark colours.

## Caching

Folder: [`caching/`](caching/)

### Distributed cache

- [Redis](caching/redis/)
- [Valkey](caching/valkey/)
- [Memcached](caching/memcached/)

### In-process (local) cache

- [Ehcache](caching/ehcache/)
- [Caffeine](caching/caffeine/)

### In-memory data grid

- [Hazelcast](caching/hazelcast/)
- [Apache Ignite](caching/ignite/)
- [Infinispan](caching/infinispan/)

## Databases

Folder: [`databases/`](databases/)

### SQL: relational

- [PostgreSQL](databases/postgres/)
- [MySQL](databases/mysql/)
- [MariaDB](databases/mariadb/)

### SQL: distributed

- [CockroachDB](databases/cockroachdb/)

### SQL: analytics (columnar)

- [ClickHouse](databases/clickhouse/)

### NoSQL: document

- [MongoDB](databases/mongodb/)

### NoSQL: wide-column

- [Cassandra](databases/cassandra/)

### NoSQL: key-value

- [DynamoDB](databases/dynamodb/)

### NoSQL: graph

- [Neo4j](databases/neo4j/)

### Time-series

- [TimescaleDB](databases/timescaledb/) (SQL, built on PostgreSQL)
- [InfluxDB](databases/influxdb/)

## Messaging

Folder: [`messaging/`](messaging/)

### Event streaming (log-based)

- [Kafka](messaging/kafka/)
- [Apache Pulsar](messaging/pulsar/)

### Message brokers

- [RabbitMQ](messaging/rabbitmq/)
- [ActiveMQ Artemis](messaging/activemq-artemis/)
- [NATS](messaging/nats/)

### Managed cloud messaging

- [Amazon SQS/SNS](messaging/sqs-sns/)

## Search

Folder: [`search/`](search/)

### Full-text search

- [Elasticsearch](search/elasticsearch/)
- [OpenSearch](search/opensearch/)
- [Apache Solr](search/solr/)

## Vector databases

Folder: [`vector-databases/`](vector-databases/)

### PostgreSQL extension

- [pgvector](vector-databases/pgvector/)

### Dedicated vector database

- [Qdrant](vector-databases/qdrant/)
- [Milvus](vector-databases/milvus/)
- [Weaviate](vector-databases/weaviate/)

## Stream processing

Folder: [`stream-processing/`](stream-processing/)

### Library inside your app

- [Kafka Streams](stream-processing/kafka-streams/)

### Processing cluster

- [Apache Flink](stream-processing/flink/)
- [Spark Structured Streaming](stream-processing/spark-structured-streaming/)

### Change data capture

- [Debezium](stream-processing/debezium/)

## API gateways

Folder: [`api-gateways/`](api-gateways/)

### Reverse proxy / load balancer

- [Nginx](api-gateways/nginx/)
- [HAProxy](api-gateways/haproxy/)
- [Envoy](api-gateways/envoy/)
- [Traefik](api-gateways/traefik/)

### API gateway

- [Spring Cloud Gateway](api-gateways/spring-cloud-gateway/)
- [Kong](api-gateways/kong/)

## Coordination

Folder: [`coordination/`](coordination/)

### Coordination / key-value store

- [ZooKeeper](coordination/zookeeper/)
- [etcd](coordination/etcd/)

### Service discovery

- [Consul](coordination/consul/)

## Containers

Folder: [`containers/`](containers/)

### On one computer

- [Docker](containers/docker/)
- [Docker Compose](containers/docker-compose/)

### On many computers

- [Kubernetes](containers/kubernetes/), using k3s
- [Helm](containers/helm/)
- [OpenShift](containers/openshift/) (a page to read, no program)

## Observability

Folder: [`observability/`](observability/)

### Metrics

- [Prometheus](observability/prometheus/)

### Dashboards

- [Grafana](observability/grafana/)

### Logs

- [Loki](observability/loki/)

### Tracing

- [Jaeger](observability/jaeger/)
- [Zipkin](observability/zipkin/)

### Instrumentation standard

- [OpenTelemetry](observability/opentelemetry/)

## Security

Folder: [`security/`](security/)

### Identity and login

- [Keycloak](security/keycloak/)

### Secrets management

- [HashiCorp Vault](security/vault/)

## Storage

Folder: [`storage/`](storage/)

### Managed object storage

- [Amazon S3](storage/s3/)

### Self-hosted object storage

- [MinIO](storage/minio/)
- [Ceph](storage/ceph/)

## Concepts

Folder: [`concepts/`](concepts/)

Ideas that several of these technologies share, rather than technologies themselves.

### Many servers

- [Sharding](concepts/sharding/)
- [Replication](concepts/replication/)
- [Consistent hashing](concepts/consistent-hashing/)

### Speed and protection

- [Caching patterns](concepts/caching-patterns/)
- [Rate limiting](concepts/rate-limiting/)

### Reliable changes

- [Idempotency](concepts/idempotency/)
- [Outbox](concepts/outbox/)
- [Saga](concepts/saga/)

## Resilience

Folder: [`resilience/`](resilience/)

### Library inside your app

- [Resilience4j](resilience/resilience4j/)

## Communication

Folder: [`communication/`](communication/)

### Question and answer

- [REST](communication/rest/)
- [GraphQL](communication/graphql/)
- [gRPC](communication/grpc/)

### An open line

- [WebSocket](communication/websocket/)

## Database tools

Folder: [`database-tools/`](database-tools/)

### Changing the tables step by step

- [Flyway](database-tools/flyway/)
- [Liquibase](database-tools/liquibase/)

### Sharing connections

- [PgBouncer](database-tools/pgbouncer/)

## Workflows

Folder: [`workflows/`](workflows/)

### Long-running work

- [Temporal](workflows/temporal/)

### Timetables

- [Quartz](workflows/quartz/)

### Large amounts of data

- [Spring Batch](workflows/spring-batch/)

## Delivery

Folder: [`delivery/`](delivery/)

### Servers from a plan

- [OpenTofu](delivery/opentofu/)

### Build, check, deliver

- [Jenkins](delivery/jenkins/)

### Kubernetes from git

- [Argo CD](delivery/argo-cd/)

## Load testing

Folder: [`load-testing/`](load-testing/)

### Pretend customers

- [k6](load-testing/k6/)
