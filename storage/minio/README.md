# MinIO

**MinIO gives you storage that speaks the same language as Amazon S3, but on your own computers.**

## The story

A small town must keep its old maps and papers for a hundred years. By law they may not leave the town, so a cloud is out of the question. Some papers everybody may read, some nobody may change, not even the mayor.

| In the story | What it shows |
| --- | --- |
| The first map | a bucket on your own computer |
| Maps for everybody | a rule that lets the public read one bucket, and only that one |
| Papers nobody can change | a lock with a date on it |
| The school brings its drawings | a link that allows one upload, without an account |
| Moving house | the same program works with any storage that speaks S3 |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The company behind MinIO has stopped working on the free edition, and its official repository is archived. This project therefore starts [the fork kept alive by PGSTY](https://github.com/pgsty/silo), which is the same server with fixes. Think about that before you choose it for something new: because the language is S3, you can move to another storage, such as [Ceph](../ceph/) or RustFS, without rewriting your program.

A lock protects against people, not against fire. Keep a copy in another place.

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
