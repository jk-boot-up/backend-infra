title Kafka
sub A food delivery app, and a shared diary that nobody tears pages out of.
node app 0 1 📱 Order app
node diary 1 1 📖 Kafka, the diary
node kitchen 2 0 🍳 Kitchen screen
node texts 2 1 💬 Text messages
node books 2 2 🧮 Accountant

# A Hungry City ~
A food delivery app is busy tonight. Orders are placed, cooked, picked up, and delivered.
* app
Many programs want to know about it: the kitchen screen, the text messages, and the accountant.
* kitchen texts books
The app could call each of them, one by one. But what if one is switched off?
> app kitchen : placed
+ app texts : placed
x app books : placed
So the app writes everything in one shared diary instead. That diary is Kafka.
> app diary : placed : ok

# Writing It Down
Each thing that happens is one line in the diary. We call it an event.
> app diary : order 1, placed
> app diary : order 1, cooked
Six orders, with four events each. That makes twenty four lines.
> app diary : 24 events : ok
= diary : 24 events
The diary has three parts, called partitions, so that several readers can work side by side.
= diary : 24 events, 3 partitions : ok

# The Order of Things
Nobody wants to read "delivered" before "cooked".
x app diary : delivered, cooked?
So every event carries its order number, as a key. The same key always goes to the same partition.
> app diary : key: order 4 : ok
= diary : order 4: one partition : ok
Inside one partition, the order never changes. Placed, cooked, picked up, delivered.
> diary kitchen : placed
> diary kitchen : cooked
> diary kitchen : delivered : ok

# Everyone Reads Everything
The kitchen screen reads all twenty four events.
> diary kitchen : 24 events
= kitchen : read 24 : ok
Reading does not remove anything. The diary is still full.
= diary : still 24 events : ok
So the accountant can come later, and also read all twenty four.
> diary books : 24 events
= books : read 24 : ok
Each reader only remembers its own place, like a bookmark.

# Sharing the Work
One reader can be too slow. So two programs may join the same group, and share the work.
= diary : 3 partitions
Kafka gives each of them some of the partitions. Together they cover all three.
> diary kitchen : partitions 1 and 2
+ diary texts : partition 3
= kitchen : same group : ok
= texts : same group : ok
And no event is read twice inside the group.

# The Crash
Now the text message program reads all the events, and sends its messages.
> diary texts : 24 events
= texts : messages sent : ok
But it crashes, before it has saved its bookmark.
! texts
It starts again, and finds its old bookmark. So the same twenty four events come again.
^ texts
> diary texts : the same 24 events : amber
And the customer reads "your food is here" twice. Annoying.
= texts : sent 2 times : bad

# Doing It Once Anyway
The cure is simple. The program keeps a list of what it has already handled.
= texts : list: order 1, order 2... : ok
If an event comes again, it looks at the list, and does nothing.
> diary texts : order 1, again : amber
= texts : already done : ok
Six orders, six messages. This time it also saves its place, so nothing is waiting after the next start.
= texts : 6 messages, place saved : ok

# All or Nothing
Sometimes several events belong together. Order seven fails half way, and is taken back.
> app diary : order 7, half
= diary : order 7 taken back : amber
Order eight works.
> app diary : order 8 : ok
A careless reader sees both, even the one that was taken back.
> diary texts : order 7 and order 8 : bad
= texts : careless : bad
A careful reader only sees order eight. This is called a transaction.
> diary books : order 8 : ok
= books : careful : ok

# The New Team
Months later, a new team wants to know everything, from the very first day.
= kitchen : a new team
With most message systems, those messages would be gone. Here, they are still in the diary.
= diary : kept on purpose : ok
The new team starts at the first line, and reads all twenty four events.
> diary kitchen : placed, the first one
> diary kitchen : all 24 events : ok

# What to Remember ~
Kafka is a shared diary. Programs write at the end.
> app diary : new event
Others read in order, each at its own speed, and nothing is removed after reading.
> diary kitchen : events
+ diary texts : events
+ diary books : events
Choose the key with care, because order is only promised inside one partition. And be ready to see an event twice.
= diary : same key, same partition : ok
= texts : seen before? skip it : ok
