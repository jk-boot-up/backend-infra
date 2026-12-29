title Quartz
sub A village bell that must ring at the right time, whoever is there.
node plan 0 1 📅 Plan (triggers)
node otto 1 1 👴 Otto
node lena 1 2 👩 Lena
node bell 2 1 🔔 Bell (job)
node book 0 2 📒 Book (database)

# Three Times, Then Stop
A village has a bell tower. The simplest plan: ring now, three times, and then stop.
> plan otto : now, 3 times
> otto bell : ding : ok
> otto bell : ding : ok
> otto bell : ding : ok
In Quartz, the ringing is the job. The plan that says when, is called a trigger.

# A Rule for the Whole Year
Nobody wants to write down every single Sunday. So there is a short rule: every Sunday, at nine.
= plan : every Sunday at 9 : ok
From this rule, Quartz can work out all the dates itself. The twenty second, the twenty ninth, the fifth.
> plan otto : 22 Dec, 29 Dec, 5 Jan : ok

# Not on Holidays
But the twenty ninth is a day off this year. So there is a second list, with days that do not count.
= plan : not on the 29th : amber
The rule stays as it is. That day is simply left out.
> plan otto : 22 Dec, 5 Jan, 12 Jan : ok

# One at a Time
Winding up the clock is slow work. And the plan asks for it, four times in a row, very quickly.
> plan otto : wind the clock!
+ plan otto : wind the clock!
If two people turned the handle at once, something would break. So this job says: only one at a time. The others wait.
= bell : 1 is winding, 3 wait : amber
= otto : at most 1 at once : ok

# The Rope Is Stuck
The old bell has a rusty rope. The first try fails, and the second one too.
x otto bell : ring
x otto bell : ring
A job can say: try me again at once. The third time, it works. But it has to know when to stop trying.
> otto bell : ring : ok

# The Bell-Ringer Overslept
It is time to ring, but Otto is asleep.
! otto
> plan otto : ring now!
= bell : silence : bad
Then he wakes up. What now? For every plan, you can decide: ring it late, or skip it, and wait for the next time. Here, he rings it late.
^ otto
> otto bell : DONG, a bit late : ok

# Written in a Book
Until now, Otto had everything in his head. When the tower closes, it is all forgotten. So he writes it in a book.
* book
> otto book : big bell, tomorrow
The tower is closed, and opened again. The plan is still there.
! otto
^ otto
> book otto : big bell, tomorrow : ok

# Two Ringers, One Bell
Now Lena helps too. Both read the same book. Five rings are planned.
* lena
> book otto : 5 rings
+ book lena : 5 rings
For each ring, the first one puts a mark in the book. So the village hears five, and not ten.
> otto bell : some of them : ok
> lena bell : the others : ok
= bell : 5 rings : ok
And when Otto goes home, Lena carries on alone.
! otto
> lena bell : DONG : ok

# What to Remember ~
Quartz starts your work at the right time. You decide what happens when a time is missed, and whether two may run at once.
> plan otto : now!
> otto bell : ring : ok
With a book, the plan survives a restart, and several ringers can share the work.
> book lena : and me too : ok
