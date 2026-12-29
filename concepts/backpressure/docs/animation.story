title Backpressure
sub An apple orchard in autumn, fast pickers, and one slow juice press.
node pickers 0 1 🧺 Pickers
node pile 1 1 🍎 Pile of baskets
node press 2 1 🧃 Juice press
node bin 1 2 🗑️ Compost
node tree 0 0 🌳 Trees

# Two Speeds
In an orchard, the pickers fill five baskets of apples every minute. The juice press can empty only three.
> pickers pile : 5 a minute
> pile press : 3 a minute
So every minute, two baskets are left over. After one hour, more than a hundred baskets stand in the yard.
= pile : 123 baskets : amber
> pickers pile : 5 a minute
After eight hours, almost a thousand. And the oldest apples have waited for more than three hours.
= pile : 963 baskets : bad
= press : these are old! : bad
In a program, the pile is memory. And one day, it is full.

# A Full Pile Means Stop
Would a bigger yard help? No. It would only take longer until it is full. So we do the opposite, and make the pile small. Twenty baskets, and no more.
= pile : 20 at most : ok
When it is full, the pickers have to pause, until there is room again.
> pile pickers : full, please wait : amber
> pile press : 3 a minute
> pickers pile : just 3 more : ok
Now no apple waits longer than six minutes.
= press : fresh apples : ok

# Not One Basket Less
But do we not lose juice if the pickers pause? Let us count. With the endless pile, one thousand four hundred and forty baskets in a day.
> pile press : 1440 baskets
= press : 1440 with an endless pile
With the small pile, exactly the same. The press was always busy, and it was the press that decided.
= press : 1440 with a small pile : ok
The only difference: the other apples are still fresh, and still on the tree.
= tree : 943 baskets, still fresh : ok

# Or Throw the Oldest Away
Sometimes the pickers cannot stop. Think of a thermometer that sends a number every second. It does not wait for you.
> pickers pile : I cannot stop : amber
Then you have to decide what to lose. For example the oldest basket, because a new one is worth more.
> pile bin : the oldest : amber
> pile press : only fresh ones : ok
That is fine for temperatures. It is not fine for orders that somebody has paid for.
= bin : 943 baskets : bad

# The Press Says How Many
There is an even better way. The pickers do not push at all. The press asks. Three baskets, please.
- pile
> press pickers : 3, please : ok
> pickers press : 3 baskets : ok
And when it is ready for more, it asks again.
> press pickers : 3 more, please : ok
> pickers press : 3 baskets : ok
So nothing piles up anywhere. Nothing is picked before somebody can use it.
= pickers : picked: 12 : ok
= press : asked for: 12 : ok

# What to Remember ~
A pile helps for a short rush. When one side is always faster, it only hides the problem.
> pickers pile : a short rush : ok
So every pile needs a limit. And then, choose. Wait, throw away, or let the slow one ask.
> pile pickers : wait : ok
> pile bin : or throw away : amber
> press pickers : or ask : ok
