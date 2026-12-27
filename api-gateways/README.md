# API gateways

The front door of a website: sharing, protecting and routing requests.

- [Nginx](nginx/): Nginx stands at the front door of a website. It hands out simple pages itself and passes the rest to the programs behind it.
- [HAProxy](haproxy/): HAProxy spreads visitors over many servers and watches the servers all the time, so nobody is sent to one that is ill.
- [Envoy](envoy/): Envoy is a careful messenger between programs: it tries again, gives up in time, and lets a new version meet only a few visitors first.
- [Traefik](traefik/): Traefik is a front door that notices by itself when something behind it changes. Nobody has to restart it.
- [Spring Cloud Gateway](spring-cloud-gateway/): Spring Cloud Gateway is a front door you write in Java, so its rules can be as clever as your own code.
- [Kong](kong/): Kong stands in front of your service and does the chores every public API needs: who are you, may you do this, and how often.
