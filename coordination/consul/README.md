# Consul

**Consul is a phone book for programs: it knows where each one is and leaves out those that are not well.**

## The story

A food court has many kitchens. They open, close and move all the time. The waiters should not have to remember which kitchen is where. They ask the board, and the board only shows kitchens that are really cooking.

| In the story | What it shows |
| --- | --- |
| Putting a name on the board | registering a service |
| "Who makes pizza?" | asking for a service by name |
| The oven breaks | health checks: an ill kitchen vanishes from the answers |
| Tell me when it changes | a question that waits until there is news |
| The dish of the day | shared settings, and a safe change |
| One key for the cellar | a session that holds a lock |

The kitchens are small web servers inside the program; only Consul runs in Docker, in its developer mode.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A phone book is only as good as its checks: test what the service really needs. Programs should remember the last answer for a moment, so they keep working if Consul itself is away. In real use Consul runs on three or five servers, with access rules switched on.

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
