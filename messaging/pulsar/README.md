# Apache Pulsar

**Pulsar keeps messages like a log and hands them out like a queue: each group of readers chooses how it wants to share them.**

## The story

An animal clinic sends out messages all day: a dog has arrived, a cat needs a pill, a parrot can go home. The vets share the work, one screen must show everything in order, and each animal should stay with the same nurse.

| In the story | What it shows |
| --- | --- |
| The waiting room screen | an exclusive subscription: one reader, everything in order |
| Three vets share the work | a shared subscription: each message goes to one of them |
| The same nurse for each animal | a key-shared subscription |
| "I cannot do this one" | one message is handed back alone, the others stay done |
| A case nobody can solve | after a few tries it goes to a dead-letter topic |
| A reminder for later | delayed delivery |
| What happened this morning? | going back to the beginning of a subscription |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Pulsar keeps serving and storing apart, in two kinds of servers, so each can grow on its own. That is powerful and also more to run. This project uses the all-in-one "standalone" mode, which is for learning only.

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
