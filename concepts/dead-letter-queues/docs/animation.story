title Dead Letter Queues
sub A hospital for broken toys, and one parcel without an address.
node children 0 0 🧒 Children
node line 1 0 📦 Line of parcels
node bench 2 0 🧸 Workbench
node side 2 2 🗃️ Side table
node person 0 2 🧑‍🔧 Somebody

# One Parcel Stops Everything
Children send their broken toys to a toy hospital. A bear, a robot, a duck, a train, and a doll.
> children line : 5 parcels
> line bench : the bear : ok
Then comes the robot. There is no address in the parcel. It cannot be sent back. So it is tried again. And again.
> line bench : the robot : bad
> bench line : no address : bad
> line bench : the robot, again : bad
Sixty times in an hour. And behind it, all the others wait.
= line : 3 toys are waiting : bad

# Come Back Later
So we do something else. When a repair fails, the toy goes to the end of the line, with a pause. Two minutes, then four, then eight.
> line bench : the duck
> bench line : no glue, in 2 minutes : amber
> line bench : the train : ok
> line bench : the doll : ok
After six minutes, new glue arrives. The duck comes back, and now it works. Some troubles go away by themselves.
> line bench : the duck again : ok
= bench : duck repaired : ok

# A Table on the Side
But the robot still has no address. After four tries, it is enough. It goes to a table on the side, with a note that says why.
> line bench : the robot : amber
> bench side : robot, no address : amber
Now it does not stop anybody. And it is not lost either. This table is called a dead letter queue.
= line : empty : ok
= side : robot, tried 4 times : ok

# Some Things Never Get Better
Think about it. No glue: that gets better if you wait. No address: that never gets better. So why try it four times?
> line bench : the robot
Look at the reason. If waiting cannot help, the toy goes to the side table at once.
> bench side : robot, at once : ok
= side : tried once : ok
= bench : less work : ok

# Solved, and Back in the Line
Somebody looks at the side table, reads the note, and calls the family. Here is the address.
> person side : what is this?
> side person : robot, no address
Then the robot goes back into the line, just like any other toy.
> person line : the robot, with address : ok
> line bench : the robot : ok
= side : empty : ok
= bench : robot repaired : ok

# Nobody Looks at the Table
But what if nobody looks? One day, the web form forgets every address. Parcel after parcel lands on the side table, and everything seems quiet.
> children line : 40 parcels
> bench side : no address : bad
= side : 40 toys : bad
So the table needs an alarm. When there is more on it than usual, somebody has to come.
> side person : more than 10! : amber
= person : I am coming : ok

# What to Remember ~
Try again when waiting can help. Put it aside when it cannot.
> bench line : later : amber
> bench side : aside : amber
And look at the table. A side table that nobody looks at is only a slower way to lose things.
> side person : please look : ok
