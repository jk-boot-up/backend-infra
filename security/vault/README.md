# HashiCorp Vault

**Vault keeps the secrets of your programs: passwords, keys and tokens. It writes down who took what, and it prefers keys that stop working by themselves.**

## The story

A theatre has many doors and many helpers. In the past, all keys hung on a nail by the entrance. Now there is a key keeper, who gives everybody only their own keys, lends keys that melt after a while, and writes everything down.

| In the story | What it shows |
| --- | --- |
| The key cupboard | a secret is stored, and old versions are kept |
| Only your own door | rules about who may read what |
| A key that melts | a database password made for one helper, for a short time |
| Take it back | a lent key can be ended at once |
| The sealed envelope | a secret that can be opened only once |
| The secret writing | Vault encrypts for you and never gives away the key |
| The keeper's notebook | every request is written down, without the secrets |

Vault runs in its developer mode with a made-up root token, and a small PostgreSQL stands for the theatre's ticket database.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The first secret is the hard one: how does a program prove who it is? In real use it shows something its platform gives it, such as a Kubernetes identity. The developer mode forgets everything when it stops and must never be used for real secrets.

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
