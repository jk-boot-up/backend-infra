# backend-infra

Hands-on projects with databases, caches, message brokers and other backend infrastructure.

Linked technologies have a folder in this repository. The ones marked "Planned" get a folder when work on them starts. Some tools fit more than one type; each is listed under its most common use.

## Caching

Folder: [`caching/`](caching/)

### Distributed cache

- [Redis](caching/redis/)
- Valkey (Planned)
- Memcached (Planned)

### In-process (local) cache

- [Ehcache](caching/ehcache/)
- Caffeine (Planned)

### In-memory data grid

- Hazelcast (Planned)
- Apache Ignite (Planned)
- Infinispan (Planned)

## Databases

Folder: [`databases/`](databases/)

### SQL: relational

- [PostgreSQL](databases/postgres/)
- MySQL (Planned)
- MariaDB (Planned)

### SQL: distributed

- CockroachDB (Planned)

### SQL: analytics (columnar)

- ClickHouse (Planned)

### NoSQL: document

- [MongoDB](databases/mongodb/)

### NoSQL: wide-column

- Cassandra (Planned)

### NoSQL: key-value

- DynamoDB (Planned)

### NoSQL: graph

- Neo4j (Planned)

### Time-series

- TimescaleDB (SQL, built on PostgreSQL) (Planned)
- InfluxDB (Planned)

## Messaging

Folder: [`messaging/`](messaging/)

### Event streaming (log-based)

- [Kafka](messaging/kafka/)
- Apache Pulsar (Planned)

### Message brokers

- [RabbitMQ](messaging/rabbitmq/)
- ActiveMQ Artemis (Planned)
- NATS (Planned)

### Managed cloud messaging

- Amazon SQS/SNS (Planned)

## Search

Folder: `search/` (planned)

### Full-text search

- Elasticsearch (Planned)
- OpenSearch (Planned)
- Apache Solr (Planned)

## Vector databases

Folder: `vector-databases/` (planned)

### PostgreSQL extension

- pgvector (Planned)

### Dedicated vector database

- Qdrant (Planned)
- Milvus (Planned)
- Weaviate (Planned)

## Stream processing

Folder: `stream-processing/` (planned)

### Library inside your app

- Kafka Streams (Planned)

### Processing cluster

- Apache Flink (Planned)
- Spark Structured Streaming (Planned)

### Change data capture

- Debezium (Planned)

## API gateways

Folder: `api-gateways/` (planned)

### Reverse proxy / load balancer

- Nginx (Planned)
- HAProxy (Planned)
- Envoy (Planned)
- Traefik (Planned)

### API gateway

- Spring Cloud Gateway (Planned)
- Kong (Planned)

## Coordination

Folder: `coordination/` (planned)

### Coordination / key-value store

- ZooKeeper (Planned)
- etcd (Planned)

### Service discovery

- Consul (Planned)

## Observability

Folder: `observability/` (planned)

### Metrics

- Prometheus (Planned)

### Dashboards

- Grafana (Planned)

### Logs

- Loki (Planned)

### Tracing

- Jaeger (Planned)
- Zipkin (Planned)

### Instrumentation standard

- OpenTelemetry (Planned)

## Security

Folder: `security/` (planned)

### Identity and login

- Keycloak (Planned)

### Secrets management

- HashiCorp Vault (Planned)

## Storage

Folder: `storage/` (planned)

### Managed object storage

- Amazon S3 (Planned)

### Self-hosted object storage

- MinIO (Planned)
- Ceph (Planned)

## Concepts

Folder: [`concepts/`](concepts/)

Ideas that several of these technologies share, rather than technologies themselves.

- [Sharding](concepts/sharding/) (Planned)
