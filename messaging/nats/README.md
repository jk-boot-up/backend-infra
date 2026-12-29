# NATS

**NATS is a very small, very fast messenger. Programs talk about subjects, and anyone who is interested listens.**

## The story

A farm has sensors in every field, pumps that can be asked a question, and a farmer who is often out of reach. Some messages only matter now. Others must be waiting when the farmer comes back.

| In the story | What it shows |
| --- | --- |
| Listening to the fields | subjects with wildcards |
| Asking a pump | request and reply |
| Three helpers, one bell | a queue group: each message goes to one of them |
| Nobody was listening | plain NATS forgets a message nobody hears |
| The diary | JetStream stores messages and plays them again |
| Handling each job once | acknowledging: what is not confirmed comes again |
| The gate's last state | a key-value bucket that also remembers how it changed |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

There are two promises to choose from. Plain NATS delivers at most once and keeps nothing. JetStream, which is part of the same server, stores messages and delivers at least once.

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
