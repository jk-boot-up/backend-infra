# Keycloak

**Keycloak is the reception desk for all your programs: people log in there once, and every program gets a pass it can check.**

## The story

A sports club has a booking app, a gym door and a cleaning robot. Nobody wants three passwords, and the booking app should never see one at all. The reception desk checks who you are and hands out a pass with your name and your rights, valid for a few minutes.

| In the story | What it shows |
| --- | --- |
| Logging in at the desk | the app sends people to Keycloak and gets a code, never the password |
| The pass | a signed token with a name and roles |
| The gym door | checking a pass without asking the desk each time |
| A forged pass | one changed letter, and the signature no longer fits |
| A stolen code | why the app keeps a secret of its own (PKCE) |
| The robot | a program that logs in for itself |
| Guessing passwords | the desk closes for somebody who guesses too often |
| Good night | logging out ends the session everywhere |

Everything runs on your own computer. The members and passwords in [`club.json`](src/main/resources/club.json) are made up for this story.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Never build your own login if you can avoid it. A pass stays valid until it runs out, even after logging out, so make it short-lived. Checking a pass always means signature, issuer, audience and time, not only the name inside. This project starts Keycloak in its developer mode; a real one needs HTTPS and a database.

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
