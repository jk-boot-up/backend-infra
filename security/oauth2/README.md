# OAuth2 and OpenID Connect

**OAuth2 lets a program use something that belongs to you, without ever seeing your password. OpenID Connect adds a note that says who you are.**

## The story

Olga wants a calendar with her holiday photos. The photos are in an online album, and the calendar is made by a little shop. The shop needs the photos. It does not need her password, and it does not need to be able to delete anything.

| In the story | What it shows |
| --- | --- |
| Here is my password | why sharing a password is a bad idea |
| Ask Olga first | the authorization code flow |
| Only looking | scopes |
| Somebody steals the code | PKCE, and codes that work once |
| The wrong door | registered redirect addresses |
| The token runs out | refresh tokens, and exchanging them |
| Olga changes her mind | taking a permission back |
| Who are you | OpenID Connect, and the audience of a note |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

In this project, the browser, the shop and the album are classes in one program, so that you can follow every step in the code. The rules are the real ones, and one test compares the fingerprint of the secret text with the example in RFC 7636.

Do not build a login page like this yourself. Use a product, such as [Keycloak](../keycloak/), and a well-known library on the side of your program.

OAuth2 answers "what may this program do?". OpenID Connect answers "who is there?". An access token is not a proof of who somebody is, even if it often looks like it. The tokens here are random texts that the album looks up. Often they are [JWTs](../jwt/) instead.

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
