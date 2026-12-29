# Alertmanager

**Alertmanager takes all the alarms of a system and decides who is called, how often, and about what, so that people keep listening.**

## The story

In a large swimming pool, there are sensors everywhere, and all of them can ring. One cold morning, twelve telephones ring for the same reason. After a week of that, nobody picks up any more. And then somebody really falls.

| In the story | What it shows |
| --- | --- |
| One call, not twelve | grouping |
| The right telephone | routing by severity |
| The real reason | inhibition: the cause hides its effects |
| We know, thank you | silences |
| It is over | resolved notifications |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

[Prometheus](../prometheus/) decides that something is wrong. Alertmanager decides what happens then. In this project, the program plays Prometheus and rings the alarms itself, and it also plays the telephones.

The rules are in [`src/main/resources/alertmanager/alertmanager.yml`](src/main/resources/alertmanager/alertmanager.yml). The waiting times are very short there. In real life, half a minute before the first call and some hours before the next reminder are usual.

A good alarm means that a person has to do something now. Everything else belongs on a screen, for example in [Grafana](../grafana/). Alertmanager does not know who is on duty this week; services such as PagerDuty or Grafana OnCall do that.

## Run

Docker must be running. Alertmanager gets 64 MB at most, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
