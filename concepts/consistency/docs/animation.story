title Consistency
sub One choir, two villages, and a road that is sometimes full of snow.
node hill 0 0 ⛰️ Board on the hill
node valley 2 0 🏡 Board in the valley
node road 1 0 🛣️ Road
node nina 1 2 👩‍🎤 Nina
node third 1 1 ⛪ Third board

# One Choir, Two Boards
One choir, two villages. Each village has a notice board that says when the choir meets. Every change is carried over the road, and written on both.
> hill road : 8 o'clock
> road valley : 8 o'clock : ok
= hill : 8 o'clock : ok
= valley : 8 o'clock : ok

# Better No Answer
Then it snows, and the road is closed. The hill wants to change the time to nine. But the valley cannot hear it.
! road
x hill road : 9 o'clock : bad
What now? The careful way is: if I cannot write it on both boards, then I do not write it at all.
= hill : no change today : amber
= valley : 8 o'clock : ok
Nobody can change anything. But both boards still say the same. That is the choice for consistency.

# Better an Old Answer
The other way is to be helpful. The hill writes nine o'clock on its own board, and tells the valley later.
= hill : 9 o'clock : ok
= valley : 8 o'clock, and old : amber
Everybody gets an answer, at once. But half of the choir comes an hour too early. That is the choice for availability.
> valley nina : 8 o'clock : amber
As long as the road is closed, you cannot have both. You have to choose.

# The Snow Melts
While the road was closed, the valley changed the time as well. To six.
= hill : 9 o'clock
= valley : 6 o'clock
Now the snow melts, and the boards compare. The later notice wins. That is simple. But the wish of the hill is gone, and nobody was asked.
> valley road : 6 o'clock, and later
> road hill : 6 o'clock : amber
= hill : 6 o'clock : amber
With the list of singers, it is easier. Ana signed up on the hill, and Ben in the valley. Put both lists together, and nobody is lost.
> hill road : Ana
+ valley road : Ben
= road : Ana and Ben : ok

# Read What You Wrote
Nina writes five o'clock on the hill. Then she walks down to the valley, looks at the board, and it says six.
! road
> nina hill : 5 o'clock
> valley nina : 6 o'clock : bad
She thinks that she has gone mad. So she remembers the number of her own notice. She says: I have already seen number five.
> nina valley : I have seen number 5
> valley nina : not yet, please wait : ok
Not newer for everybody. But for Nina, time never runs backwards.

# Ask More Than Half
With three boards, there is a clever way. Write every change on two of them.
* third
> nina hill : 8 o'clock
+ nina third : 8 o'clock
If you then ask only one board, you may ask the wrong one. That happens in three of nine cases.
> valley nina : an old time : bad
But if you ask two, at least one of them must know the new time. Always.
> valley nina : an old time
+ third nina : 8 o'clock, and newer : ok
= nina : 8 o'clock : ok
More than half for writing, more than half for reading. The two groups always overlap.

# What to Remember ~
While the line is broken, you choose. The same answer everywhere, or an answer at once.
= hill : the right one : ok
= valley : or right now : amber
Choose for each question. For the last free seat, be careful. For the number of likes, be quick.
> nina hill : free seats: careful : ok
> nina valley : likes: quick : ok
