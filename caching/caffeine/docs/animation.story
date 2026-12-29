title Caffeine
sub An airport information desk, and a card that must stay short.
node people 0 1 🧳 Passengers
node desk 1 1 💁 Information desk
node card 2 0 🗒️ Card (Caffeine)
node tower 2 2 🗼 Control tower

# Which Gate? ~
At an airport, everybody asks the same thing: which gate does my flight leave from?
> people desk : which gate?
The desk has to phone the control tower for each answer. That is slow, and the tower gets annoyed.
> desk tower : phone call
= tower : again?! : bad
So the clerk writes the answers on a card. In a Java program, Caffeine is that card. It lives in the program's own memory.
> desk card : write it down : ok

# The Same Question All Morning
The first passenger asks. The card is empty, so the desk phones the tower, and writes down the answer: A four.
> people desk : passenger 1
> desk tower : which gate?
> tower desk : A4
> desk card : A4 : ok
Passengers two, three and four get the same answer, straight from the card.
> card desk : A4 : ok
> desk people : A4 : ok
= tower : 1 phone call : ok

# Fifty Passengers at Once
Now fifty people ask about a new flight, in the very same moment. The card has nothing yet.
> people desk : 50 at once!
Without care, that means fifty phone calls. But Caffeine lets one of them call, and the others wait a moment.
> desk tower : 1 phone call
> tower desk : B7
> desk people : B7, for all 50 : ok

# The Gate Changes
The tower moves a flight to C one. But the card still says A four. That is the wrong gate!
= tower : now C1
= card : A4 : bad
> card people : A4 : bad
So when something changes, cross out the old answer. The next question gets the new one.
> desk card : cross it out : amber
> desk tower : which gate?
> desk card : C1 : ok

# Answers Grow Old
But what if nobody tells the desk about a change? So every answer also has an age limit. Here, five minutes.
= card : C1, good for 5 minutes : ok
After four minutes, the card is still used.
> card desk : C1 : ok
After six minutes, the answer is too old. The desk asks again, and hears: C nine.
= card : too old : amber
> desk tower : which gate?
> desk card : C9 : ok

# The Card Is Full
The card is small. It has room for ten answers, and people have asked about thirty one flights.
> desk card : 31 flights
= card : room for 10 : amber
So some answers must go. Caffeine keeps the ones that are asked for often, and drops the others.
> card desk : rarely asked: out : amber
The flight that everyone asks about is still there.
= card : the popular one stays : ok

# How Well Did It Go
At the end of the day, the desk looks at its numbers.
= desk : looking at the numbers
Forty nine answers came from the card, and thirty one from the tower. Counting this tells you if the card is worth having.
= card : 49 answers : ok
= tower : 31 phone calls

# What to Remember ~
Caffeine keeps ready answers inside your own Java program. That is the fastest place there is.
> card desk : at once : ok
But it lives in one program only. A second program has its own card, and after a restart, the card is empty. If several servers must share, use something like Redis as well.
= card : one program, own memory : amber
