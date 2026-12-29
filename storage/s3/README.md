# Amazon S3

**Amazon S3 is a cloak room for files. You hand over a file with a name on it and get it back whenever you want, no matter how big or how many.**

## The story

A wedding photographer keeps every picture and every film. A laptop would be full after two weddings, and it could fall into the lake. So everything goes to S3: single photos, a big film in pieces, and a link for the couple so they can look without an account.

| In the story | What it shows |
| --- | --- |
| Handing in the photos | buckets, and names that look like folders |
| The big film | uploading in pieces, and reading only a part |
| Deleted by mistake | versions bring a file back |
| Two assistants, one name | "only if it is not there yet" |
| A link for the couple | a signed link that works for a limited time |
| Old photos cost less | a rule that moves and removes files by itself |

It runs against [Moto](https://github.com/getmoto/moto), a free stand-in for Amazon's services on your own computer. No Amazon account is needed, nothing leaves this computer, and nothing costs money.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The stand-in does not check passwords or links as strictly as Amazon does, so test access rules against the real thing. In S3 you pay for storing, for requests, and for sending data out. New buckets are private; keep it that way and share with signed links.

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
