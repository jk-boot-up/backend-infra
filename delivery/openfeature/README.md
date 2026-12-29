# OpenFeature

**OpenFeature is one common way to ask "is this switched on for this person?", so that new things can be delivered first and opened later.**

## The story

A theme park has built a new ride. It is finished, it is standing there, and still the gate is closed. First the people who work there may ride, then a few guests, then half of them. And when the wheel squeaks, one switch is enough.

| In the story | What it shows |
| --- | --- |
| Built, but not open | delivering and opening are two things |
| Only for those who work here | a rule about the person |
| A few guests first | a rollout in percent, the same for each guest every time |
| The wheel squeaks | switching off without delivering again |
| The switch room does not answer | a default for every question |
| Which song do they like | comparing two versions |
| Take old switches away | cleaning up |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

OpenFeature is a common language, and not a switch room of its own. Behind it, you can put a product such as Unleash, flagd, Flagsmith or LaunchDarkly, and change it later without touching your code. This project uses the small one that is kept in memory.

Every switch doubles the number of ways in which your program can behave. So give each one a date on which it has to go. And a switch is not a lock: if something must stay secret, or somebody must not be allowed to do it, use real permissions.

To give a new version to a few visitors at the door of your system, see [Envoy](../../api-gateways/envoy/).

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
