# HAProxy

**HAProxy spreads visitors over many servers and watches the servers all the time, so nobody is sent to one that is ill.**

## The story

A zoo sells tickets at several tills. A doorman sends each visitor to a till. He keeps looking whether every till is still open, sends a family back to the till that already has their basket, and lets a cashier finish before closing a till.

| In the story | What it shows |
| --- | --- |
| The doorman | requests shared in turn |
| A till closes without a word | health checks find out before a visitor does |
| "You were at till 2" | a cookie keeps one visitor at the same server |
| Closing a till politely | draining: no new visitors, but known ones may finish |
| The children's door | choosing servers by the address of the page |
| Pushing in | a limit on requests from one visitor |

The tills are small web servers inside the program; only HAProxy runs in Docker. The whole configuration is in [`zoo.cfg`](src/main/resources/zoo.cfg).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A health check should test what the server really needs, such as its database, but it must be cheap, because it runs all the time. Keeping visitors at one server makes life easier for old programs. New ones should keep the basket somewhere shared.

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
