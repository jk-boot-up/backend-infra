# WebSocket

**A WebSocket is one line that stays open, so that both sides can speak at any moment.**

## The story

An auction house sells an old clock. People sit at home and want to hear every bid in the moment it is made. With ordinary web calls, they would have to ask "anything new?" every second. So they call once, and nobody hangs up.

| In the story | What it shows |
| --- | --- |
| Anything new | polling: many questions, few answers |
| The line stays open | one handshake, then an open connection |
| Everybody hears it | the server speaks first, to everybody |
| Only for one | or to one person |
| Are you still there | ping and pong find dead lines |
| The line breaks | a lost connection and missed messages |
| What did I miss | catching up with the number of the last message |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

An open line only carries messages. It does not remember them: numbering, catching up and logging in are your own work, as the story shows. In the browser and on the internet, use the encrypted form, `wss`.

If only the server has something to say, Server-Sent Events are simpler. With several servers, a bid that arrives at one of them must reach the listeners of all the others; a broker such as [Redis](../../caching/redis/) or [NATS](../../messaging/nats/) passes it on.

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
