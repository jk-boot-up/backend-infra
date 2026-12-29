# Kubernetes

**You write down what you wish for, and Kubernetes keeps comparing the wish with what is really there, and repairs the difference.**

## The story

A dangerous coast needs three lamps that never go out. A keeper who lights them once is not enough: lamps break, storms come, and one day they should shine in another colour. So the wish is written down, and somebody checks it all night long.

| In the story | What it shows |
| --- | --- |
| The wish | a Deployment in [`lamps.yaml`](coast/lamps.yaml) |
| A lamp goes out | a lost pod is replaced by a new one |
| One name for all of them | a Service in front of many pods |
| A storm is coming | scaling by changing one number |
| A new colour, without darkness | settings in a ConfigMap, and a rolling update |
| A broken delivery | a bad version never replaces the good one, and undo |
| A lamp that is stuck | readiness and liveness checks |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Pods come and go, so never keep important data only inside one, and never rely on a pod's name or address. Always set memory limits and both checks. Kubernetes is a lot of machinery: for a few programs on one computer, [Docker Compose](../docker-compose/) is simpler.

This project uses **k3s**, a complete but small Kubernetes. The same file works on a large cluster.

## Run

Docker must be running, with about 1 GB of free memory for it. The program starts a whole small cluster in one container and removes it when it ends. That container runs in privileged mode, because it has to start containers of its own, so only run it on your own computer. The cluster downloads a few small images on every run, so it needs the Internet.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
