# Avro and schemas

**Avro packs messages tightly with the help of a form that both sides know, and keeps old and new programs able to read each other while the form changes.**

## The story

Gardeners all over the country send each other seeds, with a small form in every packet. Over the years, the form changes. Some gardeners are quick and use the new one at once. Others still have a drawer full of old ones, and both must be able to read each other.

| In the story | What it shows |
| --- | --- |
| Everything written out | what JSON costs |
| A form both sides know | a schema, and compact messages |
| A new line on the form | adding a field with a default: forward and backward compatible |
| The office says no | a schema registry that checks new forms |
| A line gets a new name | aliases, and their limits |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Reading and packing are done by the real Avro library. The office is a schema registry in a few lines, kept inside the program so that it needs no server. For real work, take one that exists, such as Apicurio Registry or the one from Confluent.

They all do the same: every form gets a number, only the number travels with the message, and a new form is refused when somebody could no longer read it. How strict that check should be can be chosen. This office asks for both directions.

Forms matter most where messages live long and many programs read them, as in [Kafka](../kafka/). Protocol Buffers, which [gRPC](../../communication/grpc/) uses, solve the same problem in another way: there, every line has a number that must never change. For a small web service, plain JSON is often good enough.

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
