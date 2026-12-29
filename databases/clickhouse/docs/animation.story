title ClickHouse
sub Two million bicycle rides, and planners with big questions.
node bikes 0 1 🚲 Bicycle rides
node click 1 1 🏠 ClickHouse
node station 2 0 📍 Column: station
node minutes 2 1 ⏱️ Column: minutes
node comments 2 2 💬 Column: comments
node plan 1 2.2 👩‍💼 City planners

# Bicycles for Everyone ~
A city lends out bicycles. Every ride is one row.
> bikes click : a ride
The planners never look at one single ride. They ask about all of them: which station is the busiest?
> plan click : the busiest station?
ClickHouse is made for that. It stores each column on its own, and only reads the ones it needs.
> click station : stations
+ click minutes : minutes
+ click comments : comments

# Two Million Rides
Two million rides are stored, in big groups.
> bikes click : 2,000,000 rides
= click : 2,000,000 rides : ok
Every column goes to its own place. Similar values lie next to each other, so they can be packed very small.
= station : packed small : ok
= minutes : packed small : ok

# The Busiest Stations
Which stations are the busiest, and how long do people ride?
> plan click : count and average
The harbour, the park and the main station: six hundred thousand rides each. The museum has fewer, but longer ones.
> station click : names
+ minutes click : minutes
> click plan : museum: 29 minutes : ok

# Reading Only What Is Needed
Riders also leave comments. Those fill ninety nine percent of the disk.
= comments : 99 percent of the disk : amber
The question is about stations and minutes. So the comments are never even opened.
> station click : read : ok
+ minutes click : read : ok
x comments click : not needed
ClickHouse reads only one percent. That is the whole secret of its speed.
= click : read 1 percent : ok

# One Month Only
The rides cover six months, and each month has its own drawer on the disk.
= click : 6 months, 6 drawers
How many rides in March? Only one drawer is opened. The other five stay closed.
> plan click : March?
= click : 1 drawer opened : ok
> click plan : 344,441 : ok

# A Total That Is Always Ready
Some totals are asked for all the time. So ClickHouse can add them up, while the rides come in.
> bikes click : castle: a ride
> bikes click : castle: a ride
Two rides from the new castle station. The total is already there: forty two minutes.
= click : castle: 42 minutes : ok
> click plan : 42, at once : ok

# One Ride at a Time
But there is one thing it does not like. Twenty rides, sent one by one, leave twenty small pieces on the disk.
> bikes click : 1 ride : amber
> bikes click : 1 ride : amber
= click : 20 small pieces : bad
Later, ClickHouse tidies up, and puts them together into one. It is better to send many rides at once.
= click : 1 piece : ok

# What to Remember ~
ClickHouse answers questions about millions of rows, because it only reads the columns it needs.
> plan click : big question
> station click : only this column : ok
It is made for adding and counting, not for changing single rows. Many teams keep their daily work in PostgreSQL, and copy it here for the questions.
= click : many rows at once : ok
