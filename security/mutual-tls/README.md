# Mutual TLS

**With TLS, nobody can listen, and you know whom you are calling. With mutual TLS, the other side knows who is calling, too.**

## The story

A pharmacy phones a laboratory for the results of blood tests. Somebody is listening on the line. Somebody else pretends to be the laboratory. And the flower shop next door is simply curious.

| In the story | What it shows |
| --- | --- |
| Somebody is listening | plain HTTP, with every byte written down in between |
| A secret language | encryption with TLS |
| Is this really the laboratory | the certificate of the server |
| And who are you | the certificate of the caller |
| A real pass is not enough | who somebody is, and what they may do |
| The pass runs out | expiry, and renewing in time |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

These are real connections on your own computer: a listener in the middle writes down every byte, and the server really refuses callers without a good certificate. All keys and certificates are made fresh on every run, by an office of our own (a certificate authority), and are never saved.

TLS alone protects almost every website. Mutual TLS is mostly for programs that talk to programs, because people do not like to look after certificates. The hard part is not switching it on, but renewing every certificate in time. Let a tool do that, such as [Vault](../vault/), or a service mesh.

A program behind a proxy such as [Nginx](../../api-gateways/nginx/) or [Envoy](../../api-gateways/envoy/) does not see the caller's certificate itself: the proxy checks it and passes the name on.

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
