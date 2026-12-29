title Caching Patterns
sub A toy shop, a small shelf, and a very long corridor.
node customers 0 1 👧 Customers
node till 1 1 🧑‍💼 Till
node shelf 2 0 🏷️ Shelf (fast)
node store 2 2 🚪 Storeroom (far)

# Look at the Shelf First
A customer asks what the kite costs. The price list is in the storeroom, at the end of a long corridor.
> customers till : the kite?
> till store : walk
> store till : 12
The till writes the price on a tag, and puts it on the shelf.
> till shelf : kite: 12 : ok
The next two customers get their answer from the shelf. Nobody has to walk.
> customers till : the kite?
> shelf till : 12 : ok
> till customers : 12, at once : ok
Look at the shelf first, then walk. This is called cache aside, and it is the most common way.

# The Price Changes
In the storeroom, the price goes up to fifteen. But the shelf still says twelve.
= store : 15 : amber
= shelf : 12 : bad
> shelf customers : 12 : bad
So when a price changes, take the tag away. The next customer causes one walk, and the shelf is right again.
> till shelf : remove the tag : amber
> till store : walk
> till shelf : 15 : ok

# Change Both Together
Another way is to always change both places together. Then the shelf is never wrong.
> till store : new price
+ till shelf : new price : ok
But five new prices mean five walks. This is called write through. It is safe, and slower.
= till : 5 changes, 5 walks : amber
= shelf : 20 : ok
= store : 20 : ok

# Write Now, Walk Later
Or change the shelf now, and carry the news to the storeroom later. Five new prices, and only one walk.
> till shelf : 21, 22, 23, 24, 25 : ok
> till store : only 25, one walk : ok
That is fast. But look: a new price of thirty, and then the power fails, before anybody has walked.
> till shelf : 30
! shelf
> store till : it is 25 : bad
The new price is lost. This is called write behind. Use it only for things you can afford to lose.
= till : 30 is lost : bad

# A Hundred People, No Tag
The kite is in the news. A hundred people ask at the same moment, and there is no tag.
> customers till : 100 at once
Everybody sends a helper, and the corridor is jammed. In a computer, this can bring down the database.
> till store : walk
+ till store : walk
> till store : walk, walk, walk : bad
= store : overrun : bad
It is better to send one helper. All the others wait, and get the same answer.
= till : 1 helper, 99 wait : amber
> till store : 1 walk : ok
> till customers : for all 100 : ok

# A Toy That Does Not Exist
A child asks for a dragon. There is no dragon. So there is no tag, and every question means a walk.
> customers till : a dragon?
> till store : 20 walks : bad
> store till : no such toy
So put up a tag that says: no such toy. But only for a few minutes, because tomorrow there may be one.
> till shelf : dragon: none : ok
= till : 1 walk : ok

# All Tags Too Old at Once
Every tag has a time limit, in case somebody forgets to change it. But if all two hundred tags end in the same minute, there are two hundred walks at once.
= shelf : all end at 60 : bad
> till store : 200 walks : bad
So give each one a slightly different time. Now it is ten walks a minute, and nobody notices.
= shelf : from 50 to 69 : ok
> till store : 10 walks : ok

# What to Remember ~
A cache is a fast copy, and a copy can be old. So look there first, remove what has changed, and always set a time limit.
> till shelf : look here first : ok
And do not put things there that must be right at every moment, such as the money in an account.
= store : the truth is here : ok
