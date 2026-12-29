# ZooKeeper

**ZooKeeper keeps a few small, important facts that a group of programs must agree on: who is here, who is in charge, and whose turn it is.**

## The story

A ferry port has three control rooms. Only one may give orders to the ships. If its computer stops, another one has to take over, and never two at the same time. All of them must see a storm warning at once.

| In the story | What it shows |
| --- | --- |
| Who is here? | entries that vanish when their owner does |
| The storm flag | being told about a change instead of asking again and again |
| Who is in charge? | electing one leader |
| The leader's computer stops | another room takes over by itself |
| One ship at a time | a lock shared between programs |
| Two hands on one sheet | a change is refused if somebody else was faster |

The control rooms are three separate connections inside one program. They use Curator, the usual Java library for ZooKeeper.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

ZooKeeper is for small facts, not for data. In real use it runs on three or five servers and stays correct as long as most of them can talk to each other. A program that loses its connection must stop acting as leader until it is back.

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
