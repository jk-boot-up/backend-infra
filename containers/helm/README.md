# Helm

**Helm turns the many files a program needs on Kubernetes into one recipe with a few choices, and remembers every version, so you can go back.**

## The story

A family opens ice cream stands all over the city. Every stand needs the same things: a menu, sellers and an address. Copying three files for each stand, and changing the names by hand, soon goes wrong. So they write one recipe, and each stand only says what is different.

| In the story | What it shows |
| --- | --- |
| What is in the recipe? | a chart in [`stand/`](stand/), and `helm template` to see the result first |
| The first stand | `helm install` with a value of its own |
| Another stand, the same recipe | many releases from one chart |
| A flavour nobody knows | a schema stops wrong values before anything changes |
| A new flavour | `helm upgrade`, and a history |
| The guests want lemon back | `helm rollback` |
| Summer is over | `helm uninstall` removes every piece |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Read a chart before you install it, because it can create anything in your cluster. Do not keep passwords in the values: they are stored with every version. And stay simple: a chart with a choice for everything is harder to read than the files it replaces.

To understand what Helm installs here, look at [Kubernetes](../kubernetes/) first.

## Run

Docker must be running, with about 1.2 GB of free memory for it. You do not need to install Helm: it runs in a container too. The program starts a small Kubernetes (k3s) in one container, and removes everything when it ends. That container runs in privileged mode, because it has to start containers of its own, so only run it on your own computer. The cluster downloads a few small images on every run, so it needs the Internet.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
