title k6
sub A football stadium, a small snack kiosk, and a rehearsal for half-time.
node owner 0 0 🧑‍💼 Owner
node crowd 0 2 🏟️ Pretend crowd (k6)
node kiosk 1 1 🌭 Kiosk
node sellers 2 1 🧑‍🍳 Sellers

# A Quiet Afternoon
In a football stadium, there is a small snack kiosk with two sellers. The owner makes a promise: ninety five of a hundred customers are served within three hundred milliseconds.
= owner : 95 of 100, in 300 ms : ok
A tool called k six sends pretend customers. At first, only five every second.
> crowd kiosk : 5 a second
> kiosk sellers : easy : ok
> kiosk crowd : promise kept : ok

# Half-Time
Then comes half time. Now there are eighty every second. Nobody waits politely until the kiosk is ready. They just come.
> crowd kiosk : 80 a second : bad
> kiosk sellers : more, more, more! : bad
The line gets longer and longer. The promise is broken.
= kiosk : a very long line : bad
> kiosk crowd : promise broken : bad
And the good thing is: this was only a rehearsal. No real customer was angry.
= owner : good to know : amber

# Where Is the Limit
So where is the limit? The owner tries it, step by step. Ten a second is fine.
> crowd kiosk : 10 a second
= kiosk : fine : ok
Twenty is fine. Thirty is fine too.
> crowd kiosk : 20 a second
> crowd kiosk : 30 a second
= kiosk : still fine : ok
At sixty, the line begins to grow, and never stops.
> crowd kiosk : 60 a second : bad
= kiosk : too much : bad
Now the owner knows: somewhere between thirty and sixty, it breaks.

# Two More Sellers
So the owner hires two more sellers, and does not just hope. The same crowd comes again.
> owner sellers : 2 more
= sellers : 4 sellers : ok
> crowd kiosk : 60 a second
> kiosk crowd : promise kept : ok
Change one thing, and measure again. That is how you know that it helped.

# The Average Hides It
Now there is also a slow coffee machine. Every tenth customer has to wait for it.
= kiosk : slow coffee machine : amber
> crowd kiosk : 20 a second
The average still looks good. If you only look at that, you think that all is well.
= owner : average: fine : ok
But the slowest five of a hundred wait more than six hundred milliseconds. And these are real people.
> kiosk crowd : some wait very long : bad
= owner : promise broken : bad
So never look only at the average. Look at the slowest ones.

# What to Remember ~
Rehearse before the crowd comes. Say what you promise, add more and more visitors, and find the limit.
> crowd kiosk : more and more
> kiosk owner : here is my limit : amber
And only do this with your own systems. For somebody else, it looks like an attack.
= owner : only your own kiosk! : amber
