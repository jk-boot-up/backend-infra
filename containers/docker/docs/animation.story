title Docker
sub A puppet theatre that packs its whole stage into one trunk.
node team 0 1 🎭 Puppet team
node trunk 1 1 🧳 The trunk (image)
node north 2 0 🏘️ North town
node south 2 1 🏘️ South town
node east 2 2 🏘️ East town
node book 1 2.2 📖 Guest book
node booth 0 2.2 🎟️ Ticket booth

# Something Is Always Missing ~
A puppet theatre travels from town to town. In each town, they build the stage again, from memory.
* team
> team north : a stage
= north : no curtain! : bad
Something is always missing. It worked at home, but it does not work here.
> team south : a stage
= south : wrong lamp! : bad
So they pack the whole stage into a trunk: puppets, lamps, curtain, everything. For programs, Docker is that trunk.
> team trunk : everything : ok

# Packing the Trunk
The packing list is a small file, called a Dockerfile. Take an empty stage. Add a puppeteer. Add the play.
> team trunk : an empty stage
> team trunk : a puppeteer
> team trunk : the play
Docker follows the list, and closes the trunk. This is called an image.
= trunk : packed : ok

# Two Towns, One Show
Now the trunk is opened in two towns, at the same time. An opened trunk is called a container.
> trunk north : open : ok
+ trunk south : open : ok
Both towns see the Dragon and the Baker. Exactly the same, because it is the same trunk.
= north : The Dragon and the Baker : ok
= south : The Dragon and the Baker : ok

# One New Line
The play gets a second baker. Must everything be packed again?
> team trunk : a second baker
No. The trunk has layers, one on top of the other. Only the last one is new. The two below are used again.
= trunk : 1 layer new, 2 used again : ok
East town gets the new trunk. North town still plays the old one, until somebody changes it.
> trunk east : the new play : ok
= east : ... and the Two Bakers : ok
= north : The Dragon and the Baker

# Scribbles on the Stage
In north town, somebody draws a dragon on the stage. South town does not have it. Each stage is on its own.
= north : a drawing : amber
= south : no drawing : ok
Then north town gets a fresh stage from the trunk. The drawing is gone. What you write in a container disappears with it.
! north
^ north
> trunk north : open a fresh one : ok
= north : no drawing : ok

# The Guest Book
But the guest book must never be lost. So it does not live on the stage. It has its own place, called a volume.
* book
> north book : What a dragon! : ok
That stage is taken down. The next one opens the same book, and it is all still there.
! north
> book south : What a dragon! : ok
^ north

# The Ticket Booth
The ticket booth wants to reach the theatre. Both stand in the same street, and there, a name is enough.
> booth south : theatre? : ok
> south booth : here I am : ok
Somebody in another street asks for the same name. Nobody by that name. In Docker, a street is called a network.
x east south : theatre?

# A Greedy Puppet
One puppet wants more, and more, and more. Without a limit, it would take everything from the others.
> trunk east : a greedy puppet : bad
= east : more! more! : bad
It may use sixteen megabytes. When it wants more, Docker stops it.
! east
Meanwhile, north town has noticed nothing.
= north : the show goes on : ok

# Who Is in Charge Here?
Who is standing on the stage? Not the boss of everything, but only a puppeteer.
= north : user: puppeteer : ok
He tries to change the play, while it is on. Refused. If somebody breaks in, he cannot do more than that either.
= north : change the play? refused : ok

# The Curtain Falls
The show is over. Docker does not simply pull the plug. It asks politely first.
> team south : please stop
South town finishes its work. The curtain falls, and it ends well. A program should always listen for this.
= south : the curtain falls : ok

# What to Remember ~
An image is the packed trunk. A container is one opened trunk. And what must not be lost goes into a volume.
> trunk north : open : ok
> north book : keep : ok
Keep the trunk small. Never pack passwords into it. And do not let the puppets be in charge.
= trunk : small, no passwords : ok
