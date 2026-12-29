title Avro and Schemas
sub Gardeners, seeds, and a form that changes over the years.
node old 0 0 👴 Old gardener
node young 0 2 👩‍🌾 New gardener
node packet 1 1 ✉️ Packet
node office 2 1 🏢 Form office

# Everything Written Out
Gardeners send each other seeds. In every packet is a note. Plant: tomato. Seeds: twenty five.
> old packet : plant: tomato, seeds: 25
= packet : 29 bytes : amber
On every single note, the words plant and seeds are written out again. With a million packets, that is a lot of ink.
= packet : the same words, again : bad

# A Form Both Sides Know
So they agree on a form, and an office keeps it. The first line is the plant, the second line is the number of seeds.
> old office : our form
= office : form 1 : ok
Now only the values are in the packet. Tomato, twenty five. And in front, the number of the form.
> old packet : 1, tomato, 25 : ok
= packet : 9 bytes : ok
Whoever opens it looks up the form, and knows what the values mean.
> office young : form 1
> packet young : tomato, 25 seeds : ok

# A New Line on the Form
Some years later, they want to write down the colour as well. The new form has a third line. And it says: if there is nothing, then the colour is unknown.
> young office : with colour
= office : form 2 : ok
The new gardener opens an old packet. No colour? Then it is unknown.
> packet young : tomato, 25, unknown : ok
And the old gardener opens a new packet. He does not know the third line, and simply skips it.
> packet old : pepper, 10 : ok
So nobody has to change at the same time as anybody else. That is the whole point.

# The Office Says No
Now somebody wants a new line that everybody must fill in. The month. But what about all the old packets? They have no month.
> young office : the month, always! : amber
> office young : no, old packets have none : bad
Somebody else wants to write the number of seeds as a word. Then nobody could count any more.
> young office : seeds as a word : amber
> office young : no : bad
The office says no before the first packet is sent. Later, it would be too late.
= office : still form 2 : ok

# A Line Gets a New Name
And what if you only want a better name? Amount, not seeds. The new form can remember the old name. So old packets are no problem.
> packet young : amount: 25 : ok
But an old gardener looks for seeds in a new packet, and does not find it.
> packet old : seeds? : bad
> office young : no, not like this : amber
So a new name costs more than it seems. Often it is wiser to live with the old one.
= office : keep the old name : ok

# What to Remember ~
Agree on a form. Then messages are small, and everybody knows what they mean.
> old packet : small : ok
> packet young : and clear : ok
Add lines, and give them an answer for the past. Do not take away, and do not rename.
> young office : a new line, with a default : ok
= office : fine : ok
