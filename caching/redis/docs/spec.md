# Spec — Redis

## Purpose

Teach Redis from nothing to a cluster through one connected story, a sale day at a small online shop, with every shown result produced by real Redis servers.

## Not in scope

- Search, vectors, time series and the other extended features of Redis.
- Installing and running Redis in production.
- Benchmarks: the project counts trips and messages instead of measuring time, so results repeat.

## The problem

Beginners meet Redis as a list of commands, without the problems that make each one necessary.

## The pieces

| Role | Class |
| --- | --- |
| The product page and its cache | `ProductPage`, `Warehouse` |
| Shapes of data | `Basket`, `Popularity` |
| Selling safely | `FlashSale` |
| Orders | `OrderLine` |
| The rush | `GuardedPage` |
| The cluster | `ShopCluster`, `Slots` |
| Real servers in Docker | `RedisServer` |
| Entry point | `ShopDay` |

## Requirements

1. The program's output equals `docs/expected-output.txt` on every run.
2. The hand-written slot sum equals the client library's and a real cluster's.
3. A sale of 10 items to 100 simultaneous shoppers sells exactly 10.
4. No container, volume or network is left behind.
5. Every result on a slide is a line the program printed. No version numbers, numbered parts or line numbers in the video.

## Measured

| What | Value |
| --- | --- |
| Language and build | Java 25, Gradle wrapper |
| Tests | 20, all passing |
| Demo output | 141 lines, identical on every run |
| Moments in the story | 14 |
| Video | 28:25, 3840×2160 (4K), narrated in the amy-slow voice |

## Files every project has

`README.md` and `README.html`, `docs/` with the problem statement, prerequisites, session guide, explained text, diagram pages, spec, expected output, YouTube sheet, thumbnail and `animation.html`; `concept.toml`; `video/` with the scene script and voice settings.
