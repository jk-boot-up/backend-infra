# Envoy

**Envoy is a careful messenger between programs: it tries again, gives up in time, and lets a new version meet only a few visitors first.**

## The story

An app shows train times. The team has written a new version and is a little afraid of it. They want to show it to a few travellers first, and to themselves always. Behind the app is an old timetable computer that sometimes stumbles and sometimes falls asleep.

| In the story | What it shows |
| --- | --- |
| One in ten | a new version gets a small share of the visitors (canary release) |
| The testers | a header sends the team straight to the new version |
| It stumbles | failed requests are tried again, and the traveller never knows |
| It falls asleep | a time limit: a quick "sorry" is better than waiting |
| It is really ill | a server that keeps failing is left out for a while |
| What happened? | Envoy counts everything |

The servers are small programs inside the project; only Envoy runs in Docker. The whole configuration is in [`envoy.yaml`](src/main/resources/envoy.yaml).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Trying again helps with short hiccups and hurts when a server is overloaded, because it adds even more work. So limit the number of tries, and always set a time limit. Envoy is also the messenger inside many service meshes, such as Istio.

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
