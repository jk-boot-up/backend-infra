title Hazelcast
sub Three taxi offices that share one board.
node north 0 0 🏢 North office
node south 2 0 🏢 South office
node west 1 2 🏢 West office
node board 1 0.9 📋 Shared board

# Three Offices ~
A taxi company has three offices. Each one runs the same program.
* north south west
If each office had its own list of taxis, they would soon disagree.
= north : taxi 1 is free
= south : taxi 1 is busy : bad
With Hazelcast, the three programs share one board. There is no extra server. The board lives inside the programs themselves.
> north board : same board
+ south board : same board
+ west board : same board

# Three Offices, One Board
The three programs find each other, and form a group.
= north : connected : ok
= south : connected : ok
= west : connected : ok
North writes: taxi one is at the station. South reads it, as if it were its own list.
> north board : taxi 1: station
> board south : taxi 1: station : ok

# Finding a Free Taxi
Someone needs a taxi at the airport. Which ones are free there?
> south board : free, at the airport?
The question goes to all offices, and each looks through its own part of the board. That is quicker than carrying the whole list around.
= north : looking
= south : looking
= west : looking
> board south : taxi 3 : ok

# Two Offices, One Taxi
Both offices look at the same time. The taxi is free, for both of them.
> board north : free
+ board south : free
Lena writes her name. Then Paul writes his. The board says Paul, and Lena is forgotten.
> north board : Lena
> south board : Paul : bad
= board : Paul. Lena is lost! : bad
So looking and booking must be one single step. Lena is first. Paul is told: no.
> north board : book if free: Lena : ok
x south board : book if free: Paul
= board : Lena : ok

# Calling Every Office
The bridge is closed. Everybody must know at once.
= north : the bridge is closed!
North says it one time, and it is heard in all three offices. It is like a loudspeaker.
> north board : the bridge is closed
> board south : the bridge is closed : ok
+ board west : the bridge is closed : ok

# An Office Loses Power
Now there are three hundred taxis on the board. Each office holds a part of them.
= board : 300 taxis
The west office was holding some of them too. Then its power fails.
! west
But every entry also had a copy in another office. The two that are left still know all three hundred.
= north : had the copies : ok
= south : had the copies : ok
= board : still 300 taxis : ok

# What to Remember ~
Hazelcast lets several copies of a program share data, as if they were one program.
> north board : write
> board south : read : ok
With one copy of everything, one office may disappear. If two vanish in the same moment, some entries are gone. And it all lives in memory, so it does not replace a database.
! west
= board : one may fail, not two : amber
