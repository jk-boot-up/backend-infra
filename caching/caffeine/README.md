# Caffeine

**Caffeine keeps a small number of ready answers in your Java program's own memory, and decides by itself which ones to keep.**

## The story

At an airport, passengers keep asking the information desk which gate their flight leaves from. The desk has to phone the control tower for each answer. The clerk starts writing the answers on a card, and the card has to stay short, correct and up to date.

| In the story | What it shows |
| --- | --- |
| The same question all morning | a loading cache: ask once, then answer from memory |
| Fifty passengers at once | many threads ask for one missing answer, and only one call is made |
| The gate changes | removing one answer when the truth changes |
| Answers grow old | expiry after a fixed time, shown with a clock the program controls |
| The card is full | a size limit: the least useful answers go, the popular one stays |
| How well did it go | hit and miss counts |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Caffeine lives inside one program. Two copies of your application have two separate caches, and both are empty after a restart. When several servers must share answers, use a cache such as [Redis](../redis/) as well or instead.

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
