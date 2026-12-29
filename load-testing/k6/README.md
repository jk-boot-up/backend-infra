# k6

**k6 sends many pretend customers to a program, and tells you how it holds up before the real ones come.**

## The story

In a football stadium there is a small snack kiosk with two sellers. On a quiet afternoon, all is well. But at half-time, everybody comes at once. The owner does not want to find out on the day of the match, so there is a rehearsal.

| In the story | What it shows |
| --- | --- |
| A quiet afternoon | a small, steady load, and a promise (a threshold) |
| Half-time | much more load than the kiosk can take |
| Where is the limit | raising the load step by step |
| Two more sellers | change something, then measure again |
| The average hides it | why the slowest 5 of 100 matter more than the average |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The visitors are described in [`src/main/resources/visitors.js`](src/main/resources/visitors.js). They arrive at a steady rate, whether the kiosk keeps up or not, because real people do not wait politely for your server. If the promise is broken, k6 ends with an error, so a build can stop there ([Jenkins](../../delivery/jenkins/)).

Only test systems that belong to you, or where you have permission: a load test looks just like an attack. And do not trust exact numbers from one computer that plays both the crowd and the kiosk; this project therefore prints only clear yes and no answers.

## Run

Docker must be running. k6 gets 160 MB at most, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
