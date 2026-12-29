# REST

**REST gives every thing an address, and uses the ordinary methods of the web to read, change and remove it.**

## The story

A boat rental at a lake wants other programs to work with its boats: an app, a website, a travel agency. None of them knows how the rental's program works inside. They only need addresses, a few verbs, and honest answers.

| In the story | What it shows |
| --- | --- |
| A new boat | POST creates, and the answer says where |
| Every boat has an address | resources, and GET |
| Say it twice | PUT can be repeated, POST cannot |
| The number tells what happened | status codes, and whose mistake it was |
| Nothing new | ETag and 304: do not send what the caller already has |
| Two people, one boat | If-Match and 412: nobody overwrites the other by accident |
| Page by page | long lists in small pieces |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The server uses only the small HTTP server that comes with Java, so that you can see every step. A real service would use a framework, a description such as OpenAPI, a login, and HTTPS.

REST is the usual choice for public APIs, because everything that speaks HTTP can use it. For many fast calls between your own services, look at [gRPC](../grpc/). When clients want very different pieces of the data, look at [GraphQL](../graphql/). When the server has to speak first, look at [WebSocket](../websocket/).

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
