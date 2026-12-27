# Prerequisites

## Required

- Knowing what a website is. The video and the story need nothing else.
- To run the program: a computer with Docker running.
- To read the code: basic Java.

## Explicitly not required

- Any knowledge of Redis, databases or caching.
- Installing Redis. The program starts its own, and removes it.
- A cloud account.

## What you will need

- A JDK is optional: Gradle finds or downloads JDK 25 by itself. Everything else comes with the Gradle wrapper.
- Docker, running. The first run downloads the Redis image.
- About an hour and a half for the session guide.

## Tech stack and versions

Pinned in the project's build files, and the latest stable releases when the project was built.

| Technology | Version | Used for |
| --- | --- | --- |
| Java | 25 | the language and runtime; a Gradle toolchain finds or downloads the JDK |
| Gradle | 9.9.4 (wrapper) | build and run; nothing to install, the wrapper downloads it |
| redis.clients:jedis | 8.1.0 | Jedis: the Java client that talks to Redis |
| org.slf4j:slf4j-nop | 2.0.20 | silences the client's log messages |
| org.junit.jupiter:junit-jupiter | 6.1.3, set by junit-bom | JUnit: the tests (tests only) |
| org.junit.platform:junit-platform-launcher | 6.1.3, set by junit-bom | JUnit platform launcher, which Gradle needs to run the tests (tests only) |
| Redis (`redis:8.12.2-alpine`) | 8.12.2 | the server, in Docker |
| Docker | any recent version | starts and removes the Redis servers |
| videokit | repository tool (`tools/videokit`) | the narrated video and animation: Piper `en_US-amy-medium`, speed 0.8, longer pauses (the amy-slow voice) |
