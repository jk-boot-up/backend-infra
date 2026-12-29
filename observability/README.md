# Observability

Seeing what programs are doing, and why.

- [Prometheus](prometheus/): Prometheus asks your programs for their numbers every few seconds, remembers them, and raises an alarm when something looks wrong.
- [Grafana](grafana/): Grafana draws numbers from many places on one screen, so that everybody can see how things are going.
- [Loki](loki/): Loki collects the diaries of all your programs in one place. It only sorts them by a few labels, which keeps it small and cheap.
- [Jaeger](jaeger/): Jaeger shows the way of one request through many programs, with a clock on every step, so you can see where the time went.
- [Zipkin](zipkin/): Zipkin follows a request from program to program. Each program puts a stamp on it, and Zipkin puts the stamps together.
- [OpenTelemetry](opentelemetry/): OpenTelemetry is one common language for everything a program can report about itself. You write it once, and choose later who listens.
- [Alertmanager](alertmanager/): Alertmanager takes all the alarms of a system and decides who is called, how often, and about what, so that people keep listening.
