# gRPC

**gRPC lets programs call each other through a strict written contract, with small messages and open lines.**

## The story

In a ski resort, lifts and the control room talk to each other all day. The messages must be short, exact, and understood by old and new lifts. So they agree on one contract, and both sides are built from it.

| In the story | What it shows |
| --- | --- |
| A question, an answer | a plain call: one request, one response |
| Short words | the binary format compared with JSON |
| Tell me when it changes | server streaming |
| Many readings, one summary | client streaming |
| Both sides talk | streams in both directions |
| Not for ever | deadlines and status codes |
| An old program, a new lift | changing the contract without breaking anybody |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The contract is in [`src/main/proto/lifts.proto`](src/main/proto/lifts.proto). Gradle makes the Java classes for both sides from it, and other languages can use the very same file.

gRPC is made for calls between your own services. Browsers cannot use it directly, and you cannot read the messages with the naked eye. For a public API, [REST](../rest/) is easier for everybody. The connection here is not encrypted, because it never leaves your computer; a real one must be.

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
