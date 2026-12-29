title Load Balancing
sub A passport office, several counters, and a doorman who has to decide.
node people 0 1 🧍 Visitors
node doorman 1 1 🎩 Doorman
node a 2 0 🧑‍💼 Counter A
node b 2 1 👩‍💼 Counter B
node c 2 2 👨‍💼 Counter C

# One After the Other
A passport office has three counters. At the door stands a doorman, who tells everybody where to go. The simplest way is to take turns.
> people doorman : next, please
> doorman a : you go to A
> doorman b : you go to B
> doorman c : you go to C
Everybody needs three minutes. So all three clerks are equally busy, and nobody waits.
= a : 10 visitors : ok
= b : 10 visitors : ok
= c : 10 visitors : ok

# Some Visitors Take Longer
But now, every third visitor has a difficult case. Seven minutes, not one. Taking turns sends all of them to the same counter.
> doorman a : easy
> doorman b : easy
> doorman c : difficult : bad
= c : wait: 36 minutes : bad
And at the same time, the other two clerks have nothing to do.
= a : nothing to do : amber
= b : nothing to do : amber
So the doorman looks up, and sends everybody to the shortest line. Now nobody waits at all.
> doorman a : shortest line : ok
= c : wait: 0 minutes : ok

# A Faster Clerk
One clerk is twice as fast. If both get the same number of visitors, the slow one falls behind.
= a : fast, bored : amber
= b : slow, too many : bad
> doorman a : next
> doorman b : next
So the fast one gets two turns, and the slow one gets one. This is called a weight.
> doorman a : two turns : ok
> doorman b : one turn : ok
= b : fine : ok

# A Clerk Goes Home
In the afternoon, a clerk goes home. The doorman does not notice it, and keeps sending people to a closed counter.
! b
> doorman b : you go to B : bad
= b : 10 people, no clerk : bad
So he checks every few seconds who is still there. This is a health check. Only open counters get visitors.
x doorman b : anybody there? : amber
> doorman a : you go to A : ok
> doorman c : you go to C : ok

# Back to the Same Clerk
Mrs Rossi comes back with a missing photo. Her papers are still on one clerk's desk, so she should go to the same clerk again.
> people doorman : Mrs Rossi again
> doorman b : same clerk : ok
= b : her papers : ok
That is comfortable, until this clerk is ill. The papers are locked in, and the next one knows nothing.
! b
> doorman a : Mrs Rossi : amber
= a : what papers? : bad
It is better to keep the papers in a cabinet that every clerk can open. Then any counter will do.

# Many Doors, One Old Board
In a big office, there are many doors, and many doormen. They all look at one board that shows the lines. But the board is a minute old.
> people doorman : 30 at once
All of them see the same shortest line. So all thirty people run to the same counter.
> doorman b : all 30 of them! : bad
= b : 30 people : bad
There is a surprisingly simple trick. Each doorman picks two counters by chance, and takes the better one of these two.
> doorman a : some : ok
+ doorman b : some : ok
+ doorman c : some : ok
Now there are never more than six at the same counter. A little chance is better than everybody being clever in the same way.
= b : 6 at most : ok

# What to Remember ~
Taking turns is a good beginning. Look at the lines when some requests are heavier. Give strong servers more.
> doorman a : by turns
> doorman b : by length
> doorman c : by strength
And always check who is really there.
= doorman : who is open? : ok
