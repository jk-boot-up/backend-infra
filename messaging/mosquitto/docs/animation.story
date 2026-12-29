title MQTT and Mosquitto
sub A cold night in April, small thermometers, and a grower who must not oversleep.
node north 0 0 🌡️ North
node south 0 2 🌡️ South
node broker 1 1 📬 Broker (Mosquitto)
node grower 2 0 👨‍🌾 Grower's phone
node other 2 1 📱 Another phone
node lamps 2 2 💡 Lamps

# One Short Line
In a vineyard stand small thermometers. They have small batteries, and a weak radio. So a message must be very short. A name, and a value.
> north broker : north, temperature: 4
The thermometer does not know who is listening. It only knows the broker. And whoever is interested has told the broker.
> grower broker : north, please
> broker grower : 4 degrees : ok

# A Tree of Names
The names are built like a tree. Vineyard, north, temperature. Vineyard, south, wind.
> north broker : north / temperature: 3
> south broker : south / temperature: 2
> south broker : south / wind: calm
So one can ask for a whole branch. All temperatures, from everywhere.
> broker grower : 3 and 2 degrees : ok
Or everything from the south.
> broker other : 2 degrees, calm : ok

# The Last Word Stays
The thermometer reports its battery only once a day. Now somebody switches on a new phone. Does it have to wait until tomorrow?
> north broker : battery: 20 percent, keep it
= broker : keeps the last one : ok
No. The broker keeps the last message of each name, and gives it to everybody who comes later.
* other
> other broker : any batteries?
> broker other : 20 percent : ok

# The Grower Is Asleep
In the night, there is frost. The alarm rings. But the grower's phone is switched off.
! grower
> south broker : frost, minus 1 : bad
> south broker : frost, minus 2 : bad
For a phone that nobody knows, the alarm would be lost. But the broker remembers this one by its name. The alarms wait.
= broker : 2 alarms waiting : amber
^ grower
> broker grower : minus 1, minus 2 : ok
= grower : I am awake! : ok

# Last Words
And if a thermometer is silent? Is it warm, or is it dead? When it is switched on, it leaves a last message with the broker.
> north broker : if I vanish, say so : amber
= broker : keeps the last words
Then its battery runs empty. It cannot say goodbye any more. So the broker says it.
! north
> broker grower : gone without a goodbye : bad
Now the grower knows that he has to look.

# The Lamps Go On
Against the frost, there are lamps between the vines. The grower gives an order.
> grower broker : lamps, on
> broker lamps : on
But an order is not yet light. So the lamps answer with what they really do.
> lamps broker : we are on
> broker grower : they are on : ok
= lamps : warm light : ok
One name for the order, another one for the state. So you always know what is true.

# What to Remember ~
Short messages, a tree of names, and a broker that remembers the right things.
> north broker : short : ok
> broker grower : and nothing important lost : ok
It is made for things that are small, far away, and often asleep.
= north : small : ok
= grower : sometimes asleep : ok
