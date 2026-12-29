title HikariCP
sub A rowing club, a few good boats, and guests who forget to bring them back.
node guests 0 1 🧑‍🤝‍🧑 Guests (your program)
node house 1 1 🛖 Boathouse (pool)
node lake 2 1 🌊 Lake (database)
node yard 1 0 🔨 Boat yard

# A New Boat for Every Guest
At a lake, there is a rowing club. For every guest, a new boat is built. He rows for ten minutes, and then the boat is broken up.
> guests yard : a boat, please
> yard guests : a new boat : amber
> guests lake : 10 minutes
A hundred guests, a hundred new boats. Building takes much longer than rowing.
= yard : 100 boats built : bad
In a program, the boat is a connection to the database.

# A Boathouse
So the club builds a boathouse, with three good boats. Every guest takes one, and brings it back.
> yard house : 3 boats
> house guests : a boat : ok
> guests lake : 10 minutes
> guests house : thank you : ok
A hundred trips, and still only three boats. This is called a connection pool.
= yard : 3 boats built : ok

# All Boats Are Out
What if all the boats are out? Then the next guest waits, until one comes back.
= house : 0 boats : amber
> guests house : a boat, please
> house guests : one has come back : ok
But he does not wait for ever. After a while, he is told: sorry, not today. That is better than a line that gets longer and longer.
> guests house : a boat, please
> house guests : sorry, not today : amber

# Somebody Forgets to Come Back
And then there are guests who leave the boat on the other side of the lake, and walk home. One, and then another one.
> house guests : a boat
= lake : 2 lost boats : bad
Now the boathouse is empty. Nobody can row any more. And nothing is broken, it just stands still.
= house : empty, for ever : bad
This is the most common mistake with a pool. So use a safe way, where the boat always comes back, even if something goes wrong on the lake.
> guests house : always back : ok
= house : fifty trips, none lost : ok

# Clean It Before the Next Guest
One guest moves the seat, and does not put it back. The next one should not have to notice that.
> guests house : with a moved seat : amber
So the boathouse puts everything back as it was, before the boat goes out again.
= house : seat as usual : ok
> house guests : like new : ok

# More Boats Are Not Faster
On Saturday, sixty guests come. Would fifty boats not be better than four? Let us count. There are only four landing places.
= lake : 4 landing places : amber
Two boats: six hours. Four boats: three hours.
= house : 4 boats: 180 minutes : ok
Fifty boats: longer again! They all want to land at the same time, and get in each other's way.
= house : 50 boats: 346 minutes : bad
A database has only so many hands. A small pool, and a short line in front of it, is faster than a big crowd.

# What to Remember ~
Keep a few boats ready. Always bring them back.
> house guests : a boat : ok
> guests house : back again : ok
And if it is slow, do not simply buy more boats. First look at how long each trip takes.
= house : small is fine : ok
