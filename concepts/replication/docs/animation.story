title Replication
sub Three mountain huts, and one weather book that must never be lost.
node hikers 0 1 🥾 Hikers
node eagle 1 1 🏔️ Eagle hut
node marmot 2 0 🛖 Marmot hut
node fox 2 2 🛖 Fox hut

# One Book, One Hut
High in the mountains, Eagle hut keeps a weather book. Hikers read it before they climb.
> hikers eagle : how is the weather?
> eagle hikers : sunny : ok
Then the hut is snowed in. There is only one book, so nobody can read it.
! eagle
x hikers eagle : hello?

# Three Books
So three huts keep the same book. Only Eagle writes. The others copy every line. Eagle is the leader.
= eagle : leader : ok
> eagle marmot : sunny
+ eagle fox : sunny
Now hikers can read at any hut. Three readers at once are no problem either.
> hikers marmot : read
+ hikers eagle : read
+ hikers fox : read
= marmot : sunny : ok
= fox : sunny : ok

# A Copy That Is Late
Copying takes a moment. Eagle has just written: storm! But at Fox hut, the book still says sunny.
= eagle : storm : amber
= fox : sunny : bad
> hikers fox : how is it?
> fox hikers : sunny : bad
A moment later, the copy arrives. If you need the very newest line, you must ask the leader.
> eagle fox : storm : ok
= fox : storm : ok

# Lost with the Leader
Now it gets dangerous. Eagle writes: avalanche danger! It says, written down, before anybody has copied it.
= eagle : avalanche danger : amber
> eagle hikers : written down
And in that moment, Eagle is snowed in.
! eagle
Marmot takes over as the leader. But its newest line is the storm. The warning is gone.
= marmot : leader: storm : bad

# Wait for a Second Book
So the rule changes. A line counts only when two of the three books have it.
> marmot fox : avalanche danger
> fox marmot : I have it : ok
= marmot : 2 of 3: done : ok
Now Marmot is snowed in as well. Eagle is back, and has copied from Fox. The warning is still there.
^ eagle
> fox eagle : copy
! marmot
= eagle : avalanche danger : ok
More than half is called a majority. Two majorities always share at least one hut, so somebody always knows the newest line.

# Not Enough Huts
What if only one hut is left? Eagle wants to write: path closed.
! marmot
! fox
= eagle : path closed? : amber
But one book of three is not enough. So it refuses. It is better to say no, than to promise something that may get lost.
x eagle fox : path closed
> eagle hikers : not accepted : bad

# Two Leaders
One last danger. The leader is only cut off, not broken. The others choose a new leader. Then the old one comes back, and thinks it is still in charge.
= eagle : I am the leader! : bad
= marmot : I am the leader : ok
So every leader gets a number. The old one has number one, and the new one has number two.
= eagle : leader 1 : amber
= marmot : leader 2 : ok
The huts refuse every line from a smaller number. The old leader steps back, and copies the book like everybody else.
x eagle fox : clear sky : bad
> marmot eagle : hail : ok
+ marmot fox : hail : ok

# What to Remember ~
Replication keeps the same data in several places. When one place is lost, the others go on.
> marmot fox : copy : ok
+ marmot eagle : copy : ok
You choose how long to wait: fast, with a small risk of losing the newest line, or safe, and a little slower.
= marmot : fast, or safe? : amber
And copies are no backup. A mistake is copied too.
