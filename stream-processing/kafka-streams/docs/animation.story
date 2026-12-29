title Kafka Streams
sub A city with several car parks, and signs that must always be right.
node gate 0 1 🚧 Barriers
node kafka 1 1 📖 Kafka
node app 2 1 💻 Your program
node sign 3 0 🅿️ Road signs
node store 3 2 🗄️ Small store

# How Many Spaces? ~
A city has several car parks. Each barrier reports: in, or out.
> gate kafka : in
> gate kafka : in
> gate kafka : out
The signs on the road must show how many spaces are free. At every moment.
> kafka sign : in, in, out...?
= sign : how many? : bad
Kafka Streams turns this flow of events into an answer. It is a library, inside your own Java program. There is no extra server.
> kafka app : events
> app sign : free: 9 : ok

# The Sign on the Road
Each car park has ten spaces. Eleven events come from the barriers.
> gate kafka : 11 events
> kafka app : 11 events
For each one, the program adds one, or takes one away. The result lives in a small store, right next to it.
> app store : in: one less
> app store : out: one more
And each time, the sign is updated.
> app sign : new number : ok

# Asking for One Number
The program can also just look into its store. Old Town?
> app store : Old Town?
> store app : 2 free : ok
And the station?
> app store : Station?
> store app : 9 free : ok
No database was asked.
= store : right next door : ok

# When Is It Busy?
When is it busy? The program cuts the time into pieces of twenty minutes, and counts the cars.
> kafka app : events, with their time
From nine o'clock: eight cars. From nine twenty: only one. So the rush is over quickly.
= store : 9:00: 8 cars : amber
= app : 9:20: 1 car : ok

# Season Tickets
Some drivers have a season ticket. There is a second list, with their names.
= store : list of season tickets
Every car that comes in is compared with that list. Nine cars, and one of them is known. Welcome back, Mrs. Diaz!
> kafka app : 9 cars
> store app : who is it?
> app sign : Welcome back, Mrs. Diaz : ok

# The Computer Is Replaced
The computer breaks, and its disk is thrown away. The store is gone too.
! app store
One more car leaves Old Town, and nobody is counting.
> gate kafka : out : amber
But every change of the store was also written to Kafka. So a new computer reads it all back, and then catches up.
^ app store
> kafka app : all changes : ok
> app store : filled again : ok
Old Town, three. Station, nine. That is right.
> app sign : Old Town: 3 : ok

# What to Remember ~
Kafka Streams runs inside your own program, and keeps its answers in a small store.
> kafka app : events
> app store : totals : ok
Too many events? Start the same program again, and Kafka shares the work between them.
= app : start a second one : ok
