title Valkey
sub A big concert, thousands of fans, and only a few seats.
node fans 0 0.5 🎤 Fans
node robot 0 2 🤖 Robot
node shop 1 1 🎟️ Ticket shop
node valkey 2 1 ⚡ Valkey

# Twelve O'Clock ~
Tickets for a big concert go on sale at noon. Thousands of fans arrive in the same minute.
> fans shop : tickets!
> fans shop : tickets!
There are only a few seats, and some of the visitors are robots.
> robot shop : tickets tickets tickets : bad
The shop needs a fair line, and a quick memory that all its servers share. That is Valkey. It began as an open copy of Redis, and speaks the same language.
> shop valkey : remember this : ok

# The Queue Outside
Five fans arrive. Mia, Noah, Zoe, Liam, and Emma. Valkey sorts them by the time they came.
> fans shop : 5 fans
> shop valkey : name and arrival time
= valkey : Mia, Noah, Zoe, ... : ok
Two people are in front of Zoe. She reloads the page. Does she lose her place?
= fans : Zoe: 2 in front of me
> fans shop : Zoe, again
No. She is already in the line, so her first arrival time stays.
= fans : Zoe: still 2 : ok

# Letting People In
The shop lets the first two in: Mia and Noah. Valkey takes them out of the line in the same step.
> valkey shop : Mia, Noah : ok
Nobody can be let in twice. And now, nobody is in front of Zoe.
= fans : Zoe: 0 in front of me : ok

# Holding a Seat
Mia picks seat A one. The shop writes: held for Mia, but only for a short time.
> shop valkey : A1: Mia, short time : ok
Noah wants the same seat. Sorry, taken. So he picks A two, and then walks away.
x shop valkey : A1: Noah
> shop valkey : A2: Noah
His time runs out. The seat is free again, without anybody cleaning up. Now Zoe gets it.
= valkey : A2: free again : amber
> shop valkey : A2: Zoe : ok

# Paying for the Seat
Noah comes back, and wants to pay for A two. But it is no longer his.
x shop valkey : Noah pays for A2
= fans : Noah: too late : bad
Checking the name and selling the seat happen in one step, so nothing can come in between. Zoe pays, and the seat is sold.
> shop valkey : Zoe pays for A2 : ok
= valkey : A2: sold to Zoe : ok

# Someone Clicks Too Fast
A robot clicks fifty times. The shop counts the clicks of each visitor in Valkey.
> robot shop : 50 clicks : bad
> shop valkey : count
Five are answered. The rest are ignored.
= robot : only 5 answered : bad
Emma clicks once, and is answered at once.
> fans shop : Emma, 1 click
> shop fans : answered : ok

# Speaking Redis
Set and get. The very same words that you would use with Redis.
> shop valkey : SET greeting hello
> valkey shop : OK : ok
> shop valkey : GET greeting
> valkey shop : hello : ok
Most programs written for Redis work with Valkey, without any change.
= valkey : same words : ok

# What to Remember ~
Valkey is a fast, shared memory for all your servers. It is good for lines, for things that are held for a short time, and for limits.
> shop valkey : hold, count, sort : ok
It is close to Redis, but the two now grow separately. So before you use a newer command, check that both have it.
= valkey : check newer commands : amber
