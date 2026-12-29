# Pact

**Pact lets two teams test their agreement separately: one writes down what it needs, and the other checks that it still delivers exactly that.**

## The story

A dance school orders costumes from a tailor. The tailor sends a sheet with size and colour. Both have their own program and their own people, and both want to change something at any time, without a phone call and without a child in the wrong costume.

| In the story | What it shows |
| --- | --- |
| Two teams, one sheet | how a harmless change breaks somebody else |
| Write down what you need | the consumer test, and the contract file |
| The tailor looks into it | provider verification |
| What he may change | everything that nobody relies on |
| What he may not change | names and types that are in the agreement |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The agreement contains only what the school really reads. That is the clever part: the tailor sees which fields nobody uses, and may change them freely.

In real life, the two checks run in two different builds, and the file travels between them, usually through a server called the Pact Broker. Before the tailor delivers, his build asks: does this still fit everybody? In JUnit tests, the Pact extensions do most of the work that you see here in [`Agreement`](src/main/java/com/jk/explore/infra/pact/Agreement.java).

The library sends anonymous usage statistics unless it is told not to. This project switches that off in `build.gradle`.

Pact checks the form of the answers, and not whether they are right. And it needs two teams that both take part. If the other side is a stranger, use [WireMock](../wiremock/) and compare it with the real service now and then.

## Run

No server and no Docker needed: everything runs inside the program.

```bash
./gradlew run
```

## Test

```bash
./gradlew test
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
