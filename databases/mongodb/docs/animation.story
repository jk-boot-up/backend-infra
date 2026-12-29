title MongoDB
sub A museum where no two things look alike.
node museum 0 1 🏛️ The museum
node mongo 1 1 🍃 MongoDB
node paint 2 0 🖼️ A painting
node rex 2 1 🦖 Rex, a dinosaur
node coin 2 2 🪙 An old penny
node guard 0 2.2 💂 The guard

# A Museum of Everything ~
A museum wants to list everything it owns. A painting, a dinosaur, a coin.
* museum paint rex coin
A painting has a painter. A dinosaur has bones. A coin has a weight. In one table, most of the boxes would stay empty.
= paint : painter, size
= rex : bones, found
= coin : grams, metals
MongoDB stores documents. Each one can have its own shape.
> paint mongo : as it is
+ rex mongo : as it is
+ coin mongo : as it is

# Everything in One Collection
So all three go into one collection. They share a name, a kind and a hall. The rest is different for each.
> paint mongo : painter, size
> rex mongo : bones, found
> coin mongo : grams, metals
= mongo : one collection : ok

# Finding Things
Can you still search, when everything is different? Yes. Wider than seventy: that finds the painting.
> museum mongo : wider than 70?
= paint : found : ok
Made with tin: that finds the coin. Documents without that field are simply passed over.
> museum mongo : made with tin?
= coin : found : ok

# A Visitor Leaves a Comment
Visitors write comments about Rex. Leo, who is six, says: he is big!
> museum mongo : Leo: He is big!
The comments are stored inside the document of Rex. What is read together, stays together.
> mongo rex : inside Rex : ok
= rex : 2 comments : ok

# The Catalogue Grows
Now there are twenty thousand objects. Where is number four thousand, seven hundred and eleven?
> museum mongo : number 4711?
Without an index, MongoDB looks at every single document. Twenty thousand of them.
= mongo : looked at 20,000 : bad
An index is like the one at the back of a book. With it, one look is enough.
= mongo : looked at 1 : ok

# How Much Is in Each Hall
How many heavy objects are in each hall, and what do they weigh on average?
> museum mongo : heavy, by hall?
The documents go through a few stations, as on a conveyor belt. Keep the heavy ones. Group them by hall. Take the average.
= mongo : filter, group, average
> mongo museum : hall 1: 2400 objects : ok

# A Rule for New Objects
Free shape does not mean no rules. The museum decides: every object needs a name.
= mongo : rule: a name
A gift with a name is accepted. A gift without one is refused.
> museum mongo : with a name : ok
x museum mongo : without a name

# Lending a Painting
Paris wants to borrow the painting. That means two notes: the painting is away, and there is a new loan.
> museum mongo : away: yes, loan: Paris
Then Paris changes its mind. Both notes disappear together. Nothing is half recorded.
= mongo : both undone : amber
Madrid signs, and both are kept.
> museum mongo : away: yes, loan: Madrid
= mongo : both kept : ok

# The Guard Is Told
The guard wants to know when a door changes. He does not ask again and again. He is told.
> museum mongo : new door: north
> mongo guard : a door was added : ok
And when the door opens, the message says exactly what has changed.
> museum mongo : the door opens
> mongo guard : open: true : ok

# What to Remember ~
In MongoDB, things that belong together are kept together, and each can have its own shape.
> rex mongo : all of Rex, in one place : ok
But you still have to plan. What grows without end, like every visit ever, belongs in its own collection.
= mongo : no shape, but a plan : ok
