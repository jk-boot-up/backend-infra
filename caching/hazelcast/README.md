# Hazelcast

**Hazelcast lets several copies of a Java program share maps, queues and messages as if they were one program, and keeps going when one copy stops.**

## The story

A taxi company has three dispatch offices. Each office runs the same program, and all of them must see the same taxis. Then one office loses power in the middle of the evening.

| In the story | What it shows |
| --- | --- |
| Three offices, one board | a shared map: written in one member, read in another |
| Finding a free taxi | asking the map a question instead of copying it all |
| Two offices, one taxi | read-then-write books a taxi twice; an entry processor changes it in one step where it lives |
| Calling every office | a topic that all members hear |
| An office loses power | backups: every entry has a copy on another member, so nothing is lost |

The three offices are three real Hazelcast members inside one program, connected through this computer's own network address (127.0.0.1).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

One backup means one member can vanish safely. If two vanish at the same moment, some entries are gone. The map lives in memory, so it does not replace a database.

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
