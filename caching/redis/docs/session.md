# Session Guide — Redis

## Learning Objectives

By the end of the session you can:

- explain to a friend what Redis is and when a shop would want it
- choose between a plain value, a hash, a list, a set and a sorted set
- spot a gap between looking and writing, and close it
- say what is lost in a power cut and in a server failure, with each setting
- explain how a cluster decides where a key lives

## Timetable

| Start | Topic | Time |
| --- | --- | --- |
| 0:00 | The problem and the analogy | 10 min |
| 0:10 | A Note by the Till | 3 min |
| 0:13 | Look at the Notes First | 3 min |
| 0:16 | The Price Changes | 3 min |
| 0:19 | Ana Goes Shopping | 3 min |
| 0:22 | The Front Page | 3 min |
| 0:25 | The Last Lamp | 3 min |
| 0:28 | The Sale Opens | 3 min |
| 0:31 | Fewer Trips | 3 min |
| 0:34 | Telling the Packers | 3 min |
| 0:37 | Everyone Asks at Once | 3 min |
| 0:40 | The Notepad Is Full | 3 min |
| 0:43 | The Power Goes Out | 3 min |
| 0:46 | A Second Server | 3 min |
| 0:49 | The Shop Outgrows One Server | 3 min |
| 0:52 | Exercises | 10 min |

## Walkthrough

Tell the story in order and let each problem hurt before showing its fix. Stop at every question in the video and collect answers first. In the last lamp, have two people play Ana and Ben with one sheet of paper. In the power cut, ask which data was only a copy.

## Exercises

1. Change `SECONDS_TO_KEEP` to 5, open the kettle page, wait, and predict the number of database trips.
2. Add a "recently viewed" list of five products instead of three.
3. Limit each shopper to two kettles in the sale. Where must the check go, and why there?
4. Let two packers share ten orders, stop one of them halfway, and show that all ten are packed.
5. Work out the slot of `basket:{ben}` with `Slots`, and say which of the three servers holds it.
