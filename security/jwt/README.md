# JWT

**A JSON Web Token is a small pass that carries its own facts and a stamp, so that a service can check it without asking anybody.**

## The story

At a funfair, some rides are only for older children. At first, every ride phones the ticket booth about every child. Then the booth has a better idea: it checks the age once, and hands out a stamped pass that every ride can check by itself.

| In the story | What it shows |
| --- | --- |
| Ask the booth every time | why sessions in one place become a bottleneck |
| A pass that speaks for itself | header, claims and signature |
| Everybody can read it | encoded is not encrypted |
| Mia makes herself older | changed claims, and the `none` trick |
| Who owns the stamp | one shared secret, or a private and a public key |
| The pass runs out | expiry |
| A lost pass | why taking a token back is hard |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The stamps follow the real standard: `HS256` and `ES256`, made with what Java already contains, and one test compares them with the example in RFC 7515. That is for learning. In your own work, use a well-known library, and tell it exactly which kind of stamp you accept.

A real token carries more: who made it (`iss`) and whom it is meant for (`aud`). Check both.

Keep tokens short-lived, because they are hard to take back. If you have one website and one database, an ordinary session is simpler and often better. How a program gets such a token in the first place is the story of [OAuth2](../oauth2/), and [Keycloak](../keycloak/) hands them out for you.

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
