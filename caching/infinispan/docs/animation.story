title Infinispan
sub A small hotel chain, where some things are copied and others are shared out.
node north 0 0 🛎️ North desk
node south 2 0 🛎️ South desk
node west 1 2 🛎️ West desk
node cache 1 0.9 🔗 Infinispan

# Three Front Desks ~
A small hotel chain has three front desks. Each one runs the same program.
* north south west
Room prices are few, and every desk needs them all day. Guest cards are many, and nobody wants to store all of them.
= north : prices: few
= south : guest cards: many
With Infinispan, the three share their data. And for each kind of data, you choose how.
> north cache : share
+ south cache : share
+ west cache : share

# Prices at Every Desk
One desk writes a new price. A double room costs ninety.
> north cache : double room: 90
This cache is replicated. That means each desk gets its own full copy. Reading is instant, everywhere.
> cache north : 90 : ok
+ cache south : 90 : ok
+ cache west : 90 : ok
Three of three desks hold the price themselves.
= north : 90 : ok
= south : 90 : ok
= west : 90 : ok

# Guest Cards Shared Out
There are a hundred guest cards. Here, each card is kept at two desks only, not at all three.
> north cache : 100 cards
That makes two hundred copies in the whole chain, shared out over the desks. This cache is distributed.
= north : a share : ok
= south : a share : ok
= west : a share : ok
Any desk can still read any card. If it does not have it, it asks a neighbour.
> south cache : card 57?
> cache south : card 57 : ok

# The Last Room
There is one room left. North books it for Ines, and in the same moment, south wants it for Tom.
> north cache : room 12: Ines
The rule is: only write if nobody is there yet. So Ines has the room, and Tom hears: sorry, taken by Ines.
= cache : room 12: Ines : ok
x south cache : room 12: Tom
= south : taken by Ines : bad

# All or Nothing
Vera wants a room, and a parking space. Then the payment fails.
> north cache : room 14, parking 3
= north : payment failed : bad
Both are taken back. Half a booking would be worse than none.
= cache : both free again : amber
The second time, the payment works, and both are hers.
> north cache : room 14, parking 3 : ok
= cache : both for Vera : ok

# A Door Key That Stops Working
A guest gets a door key that works only for the stay.
> south cache : key, with a time limit
= cache : opens : ok
When the time is up, the key is simply gone. Nobody has to remember to delete it.
= cache : nothing there : amber

# A Desk Closes
In the end, the west desk closes for good.
! west
Because each card was kept at two desks, nothing is lost. All one hundred cards are still found.
> north cache : 100 cards?
= cache : all 100 : ok

# What to Remember ~
Infinispan lets you choose. A full copy everywhere makes reading fast, but every write goes to every desk.
> cache north : full copy
+ cache south : full copy
+ cache west : full copy
Shared out, the cache grows with every new desk. That choice matters more than any other setting.
= cache : choose for each kind of data : ok
