# Jenkins

**Jenkins runs the same list of steps for every change: build it, check it, pack it, and deliver it.**

## The story

A village newspaper is made every night: written, checked, printed, delivered. When tired people do it by hand, something gets forgotten. So the steps are written down in one file, and Jenkins goes through them, every night, in the same order.

| In the story | What it shows |
| --- | --- |
| The same steps every night | a pipeline with stages |
| Two readers at once | parallel stages |
| Ask the editor | a step that waits for a person |
| A secret stays secret | credentials, hidden in the log |
| A spelling mistake | a failed check stops everything after it |
| Always tidy up | `post` steps for failure, and for always |
| The old papers | archived artifacts |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The steps are in [`src/main/resources/jenkins/Jenkinsfile`](src/main/resources/jenkins/Jenkinsfile). In real life, this file lives next to the code it builds, and a new commit starts it. Here, the program sends it to Jenkins and presses the start button itself.

This Jenkins has no login and can only be reached from your own computer. A real one needs a login, regular updates, and as few plugins as possible, because each plugin has to be looked after. Services such as GitHub Actions or GitLab CI do the same job without a server of your own.

## Run

Docker must be running. The first start takes a few minutes, because an image with the needed plugins is built once and kept (about 660 MB). Jenkins gets 700 MB of memory at most, and is removed at the end. To free the disk space later: `docker rmi infra-lab-jenkins:1`.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
