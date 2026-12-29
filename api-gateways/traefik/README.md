# Traefik

**Traefik is a front door that notices by itself when something behind it changes. Nobody has to restart it.**

## The story

An office tower has a reception desk. Companies move in and out all the time, and the receptionist must always know who sits where. One company wants a guard at its door, another tries out new furniture on a few guests.

| In the story | What it shows |
| --- | --- |
| Who are you visiting? | choosing by the name in the address |
| A company moves in | a new route works while Traefik keeps running |
| "Third floor, please" | removing the first part of the address before passing it on |
| The guard | a password in front of a program that has none |
| New furniture for some | one in four visitors goes to the new version |
| A company moves out | its route is gone, also without a restart |

The companies are small web servers inside the program; only Traefik runs in Docker. It watches a folder, and the program changes a file in it.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Traefik can also watch Docker or Kubernetes and find new programs by itself. For that it needs access to them, and access to Docker means control over the whole computer, so this project uses a folder instead. The password in this story is made up and only protects a page on your own computer.

## Run

Docker must be running. The program starts its own throwaway servers, reachable only from this computer, and removes them when it ends.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # against real servers, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
