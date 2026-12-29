# Loki

**Loki collects the diaries of all your programs in one place. It only sorts them by a few labels, which keeps it small and cheap.**

## The story

A night train has many computers: doors, heating, kitchen. Each writes a diary. In the morning a passenger complains about a cold night in coach 7. Nobody wants to walk through the train and read every diary.

| In the story | What it shows |
| --- | --- |
| All diaries in one place | lines arrive with a few labels |
| One computer's diary | choosing by label |
| Looking for a word | searching inside the lines |
| The cold coach | reading fields out of a line while asking |
| Counting instead of reading | turning lines into numbers |
| Following one passenger's call | one number that appears in every diary it touches |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Labels should be things with few values, such as the program or the coach type. A request number belongs in the line, not in a label. And a diary is no place for passwords or private data: what is written once is copied everywhere.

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
