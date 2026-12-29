# Argo CD

**Argo CD keeps what runs in Kubernetes the same as what is written in git.**

## The story

In a theatre, there is a drawing of the stage: a red chair, a brown table. During the day, people move things, paint things, and take things away. But in the evening, the stage must look exactly like the drawing. Argo CD is the stagehand who never stops comparing the two.

| In the story | What it shows |
| --- | --- |
| The drawing and the stage | an application: a place in git, and a place in the cluster |
| A new drawing | a commit is all it takes to change what runs |
| Somebody paints the chair | self-healing: changes by hand are undone |
| No longer needed | pruning: what is gone from git is removed |
| Take it back | going back is just another commit |
| A drawing that cannot be built | a failed sync leaves the running things alone |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Each prop on the stage is a very small Kubernetes object (a ConfigMap). With real programs it works the same way. What Argo CD is told is in [`src/main/resources/lab/stage.yaml`](src/main/resources/lab/stage.yaml), including the rule that it may only read this one place in git and only build in this one namespace.

Argo CD looks at git every few minutes by itself. The story does not want to wait, so it asks it to look at once. Self-healing and pruning are switched off unless you ask for them; here, both are on.

Only the core of Argo CD runs here, without its web page and login, inside a small [Kubernetes](../../containers/kubernetes/) (k3s) in one container. [Jenkins](../jenkins/) pushes a change out when a build is finished; Argo CD works the other way round and pulls it in from git. Passwords do not belong in git, so they need another way, such as [Vault](../../security/vault/).

## Run

Docker must be running, with about 2 GB of free disk space. The first start downloads the images (a few minutes); they are kept in a Docker volume, so later starts are much faster. The cluster gets 1.5 GB of memory at most, more than any other project here, so close other large programs first, and run it only once at a time. To free the disk space later: `docker volume rm infra-argocd-images`.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
