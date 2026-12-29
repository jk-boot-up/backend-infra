title Sharding
sub A town that outgrows its post office.
node families 0 1 👨‍👩‍👧 Families
node rule 1 1 📋 The rule
node north 2 0 🏤 Office 1
node east 2 1 🏤 Office 2
node south 2 2 🏤 Offices 3 and 4
node new 1 2 🏗️ Office 5

# One Office Is Too Small
A town has one post office. It keeps parcels for four hundred families. But by now, twelve hundred families live here.
> families north : 1200 families
= north : room for 400 : amber
Eight hundred of them are sent away.
> north families : 800 sent away : bad
The town could build a bigger office. But one day, that will be full too. So it opens four offices, and divides the families. That is called sharding.
* east south
= north : some families : ok
= east : some families : ok
= south : some families : ok

# Divided by the Alphabet
Now there must be a rule: who belongs where? The first idea is the alphabet. A to F goes here, G to L goes there.
> families rule : my name is...
> rule north : A to F
+ rule east : G to L
+ rule south : M to Z
But in this town, very many names begin with M. The office for M is full, while another one is nearly empty.
= east : 100 families
= south : M: full! : bad
> south families : 300 sent away : bad

# Divided by a Mixed-Up Number
So the rule changes. It turns each name into a number that looks random. The same name always gives the same number.
> families rule : Miller
= rule : Miller = a number : amber
The number decides the office. Now all four have about three hundred families, and nobody is sent away.
> rule north : 313 families : ok
+ rule east : 308 families : ok
+ rule south : 292 and 287 : ok

# Where Is My Parcel
The Millers ask for their parcel. The rule knows at once which office it is.
> families rule : Miller's parcel?
= rule : office 2 : ok
Only that one office is asked. This is why sharding is fast.
> rule east : only here
> east families : here it is : ok

# A Question About Everybody
Now the mayor asks: how many parcels are in the whole town? No single office knows.
> families rule : how many in town?
Every office must answer, and somebody has to add it all up. Such questions become slow.
> rule north : how many?
+ rule east : how many?
+ rule south : how many?
> north rule : 313
+ east rule : 308
+ south rule : 292 and 287
= rule : together 1200 : ok
So choose the rule by the question that you ask most often.

# The Famous Family
One family is famous. Eight thousand parcels arrive for them, and all go to the same office.
> families rule : 8000 parcels
> rule south : 8000, all here : bad
= south : overrun : bad
More offices do not help, because one name always leads to one office. So this family gets sixteen boxes, with sixteen different names.
= rule : 16 boxes : amber
> rule north : 1000 : ok
+ rule east : 2000 : ok
+ rule south : 3000 and 2000 : ok

# A Fifth Office Opens
The town grows, and opens a fifth office. If the rule simply divides by five instead of four, nearly everybody belongs somewhere else.
* new
> rule families : 79% must move! : bad
So the town uses drawers. There are a thousand of them, and a family always stays in the same drawer.
= rule : 1000 drawers : ok
Now the new office just takes over two hundred drawers, with everything inside. Only one family in five moves.
> north new : some drawers : ok
+ east new : some drawers : ok
+ south new : some drawers : ok

# Two Parcels, One Number
One more trap. Every office counts its own parcels. So there are two parcels with the number one.
= north : parcel 1 : bad
= south : parcel 1 : bad
Put the office in front of the number, and they can never be mixed up, without asking each other.
= north : north-1 : ok
= south : south-1 : ok

# What to Remember ~
Sharding divides the data, so that no server has to hold all of it. A good rule spreads it evenly, and sends most questions to one place.
> families rule : a question
> rule east : only one office : ok
But it makes many things harder. First try a better index, a bigger machine, or a cache. Shard when nothing else is enough.
= rule : when nothing else is enough : amber
