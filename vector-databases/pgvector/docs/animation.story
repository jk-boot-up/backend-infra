title pgvector
sub A restaurant guide that knows what tastes alike.
node guest 0 1 😋 Guest
node pg 1 1 🐘 PostgreSQL
node curry 2 0 🍛 Red curry
node chili 2 1 🌶️ Chili
node dal 2 2 🥣 Lentil dal
node pie 0 2.3 🥧 Apple pie

# You Might Like This ~
A restaurant guide wants to say: you liked this dish, so try that one.
> guest pg : I liked the curry
But how can a computer know what tastes alike? The names do not help. Curry and chili share almost no letters.
= curry : curry
= chili : chili
Give every dish numbers for its taste. Then dishes that taste alike are close together. pgvector teaches that to PostgreSQL, right next to your ordinary tables.
= pg : taste as numbers : ok

# A Taste in Three Numbers
Three numbers, from zero to ten: how sweet, how spicy, and how crunchy.
= curry : 2 sweet, 9 spicy, 1 crunchy
= chili : 1, 8, 2
= dal : 2, 7, 1
The apple pie is far away from them: eight, one, five.
= pie : 8 sweet, 1 spicy, 5 crunchy
Three numbers are a point in space. So taste becomes a place.

# "I Liked the Curry"
The guest liked the curry. Which points are closest?
> guest pg : like the curry?
> pg curry : start here
> curry chili : close : ok
> curry dal : close : ok
Chili, and lentil dal. The apple pie does not even come near.
> pg guest : chili, lentil dal : ok

# Similar, but No Meat
The guest does not eat meat. This is where an ordinary database helps. The same question can also ask an ordinary column.
> guest pg : like curry, no meat
= chili : has meat : bad
Only the lentil dal is left.
> pg guest : lentil dal : ok
= dal : no meat : ok

# Far Away or Another Direction?
Now a very mild curry. All its numbers are only half as big. Is it far from the red curry?
= dal : a mild curry instead
By distance, yes: more than four and a half. It looks like a different dish.
> curry dal : distance: 4.64 : amber
But it points in exactly the same direction. By angle, the difference is zero. The same kind of taste, only weaker. So choose how you measure.
> curry dal : angle: 0.00 : ok

# Fifty Thousand Dishes
With fifty thousand dishes, measuring every one takes too long.
> guest pg : like this one?
= pg : measures all 50,000 : bad
An index links each dish to its neighbours. Now the search walks from one to the next, always closer.
= pg : from neighbour to neighbour : ok
> curry chili : closer
> chili dal : closer : ok
It is fast, because it may miss one now and then. Here, at least eighteen of the twenty best were found.

# A Guest's Own Taste
Someone liked apple pie, and ice cream. The average of both is a new point: the taste of this guest.
> pie guest : apple pie
= guest : sweet 8.5, spicy 0.5 : ok
What is close to that point, and not tried yet? Honey cake.
> guest pg : close to me?
> pg guest : honey cake : ok

# What to Remember ~
Things that are alike become points that are close together. The database only measures.
> curry chili : close : ok
In real systems, nobody writes these numbers by hand. A model makes hundreds of them, from a text or a picture. The search works in exactly the same way.
= pg : a model makes the numbers : ok
