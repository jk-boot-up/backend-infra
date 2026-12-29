# Ceph

**Ceph makes many ordinary disks look like one big, safe one. It keeps several copies of everything and repairs itself when a disk breaks.**

## The story

A seed bank keeps a record of every plant in the world. It must survive broken disks, because with many disks, one is always broken. Three storerooms each hold a copy, and when one is locked, the others carry on.

| In the story | What it shows |
| --- | --- |
| Three storerooms | small storage servers (OSDs) that together form one cluster |
| Where is the wheat? | the place is calculated from the name, no list is needed |
| One room is locked | reading and writing go on with two copies |
| The room is open again | it catches up by itself |
| Two rooms are locked | Ceph would rather wait than risk your data |
| The front counter | the same storage, spoken to in the language of S3 |

A whole Ceph cluster, normally many machines, runs here in one container and keeps everything in memory. The script that starts it is [`start-ceph.sh`](src/main/resources/start-ceph.sh).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Ceph is powerful and needs care: several machines, fast networks and people who know it. For one small server it is far too much. Three copies protect against broken disks, not against deleting something by mistake, so you still need backups.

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
