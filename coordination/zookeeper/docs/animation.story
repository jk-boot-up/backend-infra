title ZooKeeper
sub A ferry port with three control rooms, and only one of them in charge.
node east 0 0 🖥️ East room
node north 0 1 🖥️ North room
node west 0 2 🖥️ West room
node keeper 1 1 🦓 ZooKeeper
node dock 2 1 ⚓ The dock

# A Ferry Port ~
A ferry port has three control rooms. Only one may give orders to the ships.
* east north west dock
If two give orders at once, two ferries come to the same place.
> east dock : ship 1, come in
+ west dock : ship 2, come in : bad
= dock : crash! : bad
So the rooms need somebody who always knows who is in charge. That is ZooKeeper.
> east keeper : who is in charge?
+ west keeper : who is in charge?

# Who Is Here?
Each room signs in. The name stays on the list, as long as the room is connected.
> east keeper : east is here : ok
+ north keeper : north is here : ok
+ west keeper : west is here : ok
So the list is always true: east, north, and west.
= keeper : east, north, west : ok

# The Storm Flag
All three rooms see one flag. It is green.
= east : green : ok
= north : green : ok
= west : green : ok
North raises the storm flag. Every room is told at once, and nobody has to keep asking.
> north keeper : storm! : bad
> keeper east : red : bad
+ keeper west : red : bad
= east : red : bad
= north : red : bad
= west : red : bad

# Who Is in Charge?
Who will be the leader? The rooms sign up, one after the other, and each gets a number.
> east keeper : number 1
> north keeper : number 2
> west keeper : number 3
The lowest number is in charge. That is east, and only east.
= east : in charge : ok
> east dock : ship 1, come in : ok

# The Leader's Computer Stops
Suddenly the east room goes dark.
! east
Its name disappears from the list. The next number is north, so north is in charge now.
= keeper : north, west : amber
> keeper north : you are next : ok
= north : in charge : ok
There was no meeting, and no argument. And at no time were there two leaders.

# One Ship at a Time
Six ships want the only dock. They stand in line, in the same way: each with a number.
> north keeper : 6 ships, 6 numbers
Only the first may go in. When it leaves, the next one is called.
> north dock : one ship : ok
> north dock : the next ship : ok
Six ships served, and never more than one in the dock.
= dock : 6 served, 1 at a time : ok

# Two Hands on One Sheet
Both rooms read the timetable. It says nine o'clock.
> keeper north : 9:00
+ keeper west : 9:00
North writes nine thirty. Done.
> north keeper : 9:30 : ok
= keeper : timetable: 9:30 : ok
West wants to write ten o'clock, but read the old sheet. Refused. Read it again first.
x west keeper : 10:00

# What to Remember ~
ZooKeeper keeps a few small facts, that a group must agree on: who is here, who is in charge, whose turn is it.
> north keeper : I am here
> keeper west : north leads : ok
A program that loses its connection must stop acting as the leader, until it is back. Otherwise there may be two.
! north
= keeper : lost contact? stop leading : amber
