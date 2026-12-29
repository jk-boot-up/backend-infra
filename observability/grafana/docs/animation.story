title Grafana
sub A big aquarium, and one screen that everybody can read.
node tank 0 1 🐠 Tropical tank
node graf 1 1 📊 Grafana
node file 1 0 📄 File tank.json
node keeper 2 0 🧑‍🔬 Keepers
node visitor 2 2 🧒 Visitors

# Is the Water All Right? ~
A big aquarium has a tank full of tropical fish. The water must stay warm, but not too warm.
* tank
The numbers are all there, in a long list. But nobody can see at a glance if things go well.
> tank keeper : 25, 25, 27, 31, ... : amber
= keeper : what does it mean? : bad
Grafana takes numbers from many places, and draws them on one screen.
> tank graf : numbers
> graf keeper : a picture : ok

# The Screen Is Already There
Many people click such a screen together by hand. If the computer breaks, it is gone.
= graf : clicked by hand : amber
Here, the screen is described in a file, next to the code. Grafana reads it when it starts, and the tropical tank is on the wall.
> file graf : tank.json : ok
= graf : the tropical tank : ok

# What the Screen Shows
One panel shows the water, in degrees. Eight o'clock: twenty five.
> tank graf : 25
> graf keeper : 8 o'clock: 25 : ok
Nine o'clock, the same. Ten, twenty seven. And at eleven, thirty one.
> graf keeper : 9 o'clock: 25 : ok
> graf keeper : 10 o'clock: 27 : amber
> graf keeper : 11 o'clock: 31 : bad
In a list, you might miss it. In a picture, the line goes up.

# Look, but Do Not Touch
Visitors may look at the screen in the hall.
> graf visitor : the screen : ok
But one of them tries to hang up a new one. No. You may only look.
x visitor graf : my own screen
A keeper may change things.
> keeper graf : a new screen : ok

# Who Moved the Picture?
A keeper is in a hurry, and saves a screen with a mistake in its name: feeding tmies.
> keeper graf : Feeding tmies : bad
Grafana keeps every version. So version one is simply brought back. Feeding times.
= graf : version 1 is back : ok
> graf keeper : Feeding times : ok

# Nobody Has to Stare
Nobody wants to watch a screen all night.
= keeper : asleep
So there is a rule: if the water is over twenty nine degrees, raise the alarm. It is thirty one.
> tank graf : 31 : bad
= graf : rule: above 29 : bad
> graf keeper : alarm! : bad
Now the keeper wakes up, and the fish are saved.
= keeper : on my way : ok

# What to Remember ~
Grafana does not store your numbers. It fetches them, and draws them, so that everybody can see how things are going.
> tank graf : numbers
> graf visitor : one clear picture : ok
A good screen answers one question. Forty panels answer none.
= graf : one question : ok
