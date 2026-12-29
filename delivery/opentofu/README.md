# OpenTofu

**OpenTofu builds servers, networks and other things from a written plan, and keeps them the way the plan says.**

## The story

Every summer, a camp is built on a field: tents, and a kitchen. The plan used to be in somebody's head. Now it is written down, and OpenTofu compares the plan with the field, and does only what is missing.

| In the story | What it shows |
| --- | --- |
| A plan on paper | `plan` shows what would happen, and changes nothing |
| Build it | `apply` |
| Nothing to do | running it again is harmless |
| One more tent | changing the plan, and what follows from it |
| The storm | drift: reality has changed without the plan |
| The lost notebook | the state, and why it must be kept safe |
| A second camp | the same plan in another workspace |
| Pack up | `destroy` |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

In this lab, a tent is a small text file, so nothing here costs money or needs a cloud account. With another provider, the same commands build real servers. The plan is in [`src/main/resources/camp/camp.tf`](src/main/resources/camp/camp.tf). OpenTofu began as a copy of Terraform, and most plans work with both.

The notebook (the state) can contain secrets in plain text. Keep it in a shared, protected place with a lock, not in git and not on one laptop. What runs inside the servers is a job for other tools, such as [Helm](../../containers/helm/) or [Argo CD](../argo-cd/).

## Run

Docker must be running. The container gets 256 MB at most, and is removed at the end. The first step downloads a small plugin from the internet.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
