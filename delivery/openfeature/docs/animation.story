title OpenFeature
sub A new ride in a theme park, and one switch that opens it.
node guests 0 1 🧒 Guests
node gate 1 1 🚧 Gate
node ride 2 1 🎢 New ride
node room 1 0 🎛️ Switch room
node staff 0 2 👷 People who work here

# Built, but Not Open
A theme park has a new ride. It is finished. It stands there. But the gate asks the switch room, and the switch says: closed.
> guests gate : may we ride?
> gate room : is it open?
> room gate : closed : amber
> gate guests : not yet
So building something and opening it are two different things. You can build on Tuesday, and open on Friday.
= ride : ready : ok

# Only for Those Who Work Here
First, only the people who work here may ride. The gate now also says who is asking.
> staff gate : may I ride?
> gate room : for Tim, who works here?
> room gate : open : ok
> gate ride : Tim : ok
Pia is a guest. For her, the same gate is still closed.
> gate room : for Pia, a guest?
> room gate : closed : amber

# A Few Guests First
Then ten of every hundred guests may ride. Who? That is worked out from the name.
= room : 10 of 100 : ok
> gate ride : about 1000 of 10000 : ok
So it is not a new dice for every visit. Whoever was allowed yesterday is also allowed today.
> guests gate : I was here yesterday
> room gate : open for you again : ok
Then half of them. And everybody who was already in stays in.
= room : 50 of 100 : ok

# The Wheel Squeaks
Five thousand guests may ride. And then the wheel begins to squeak.
= ride : squeak, squeak : bad
Nobody has to take the ride apart. Nobody has to build the old one again. One switch, and it is closed for everybody.
> room gate : closed : amber
= ride : 0 guests : ok
That takes a second. And then you can look for the reason in peace.

# The Switch Room Does Not Answer
What if the switch room does not answer, or does not know the question? The gate must not stand there and think.
! room
x gate room : is it open? : bad
So every question comes with an answer for this case. When in doubt, closed.
= gate : in doubt: closed : ok

# Which Song Do They Like
A switch can also have more than two answers. Which song should be played? Half of the guests hear the old waltz, and half of them the pirate song.
> room gate : the old waltz
> room gate : the pirate song
> gate guests : one of the two
After a week, you count who came back more often. So you know, and do not have to guess.
= guests : who comes back? : ok

# Take Old Switches Away
The gate keeps a diary of all answers. The new ride has been open for everybody, for months.
= gate : open, open, open : ok
Then the switch has to go. If you leave them all, one day you have a hundred, and nobody knows what they do.
- room
> gate ride : always open : ok

# What to Remember ~
Deliver first, and open later. For a few, for half, for all.
> room gate : a few : ok
> gate ride : and more, and more : ok
Always have an answer for the case that nobody answers. And clean up behind you.
= gate : in doubt: closed : ok
= room : no old switches : ok
