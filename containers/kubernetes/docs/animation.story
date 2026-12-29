title Kubernetes
sub A dangerous coast, and lamps that must never go out.
node wish 0 1 📜 The wish
node keeper 1 1 🧑‍✈️ Kubernetes
node one 2 0 💡 Lamps
node two 2 1 💡 More lamps
node three 2 2 💡 Even more lamps
node ship 0 2.2 🚢 Ship
node name 1 2.2 🏷️ The name "coast"

# A Dangerous Coast ~
A dangerous coast needs three lamps, that never go out.
* one two three
A keeper lights them once, and goes to bed. At night, one breaks. Nobody notices.
! two
= one : burning : ok
= three : burning : ok
So the wish is written down: three lamps. And somebody checks it, all night long. That is Kubernetes.
> wish keeper : three lamps, always
> keeper two : light it again : ok
^ two

# The Wish
We do not say: light this lamp, then that one. We only say what we want to have.
> wish keeper : three lamps
Kubernetes looks at the coast. There are none yet. So it lights three. Each of them is called a pod.
> keeper one : light : ok
+ keeper two : light : ok
+ keeper three : light : ok
= keeper : wish 3, burning 3 : ok

# A Lamp Goes Out
One lamp falls into the sea.
! two
= keeper : wish 3, burning 2 : bad
Kubernetes sees the difference, and lights a new one. It does not repair the old one. The new lamp has a new name.
^ two
> keeper two : a new lamp : ok
= two : new name : ok
= keeper : wish 3, burning 3 : ok

# One Name for All of Them
Lamps come and go, and their addresses change. How can a ship find them?
= ship : which lamp? : bad
Ships only know one name: coast. It always leads to a lamp that is burning. This is called a service.
> ship name : coast? : ok
> name one : light
> name two : light
> name three : light
Sixty looks, and all three lamps have answered some of them.

# A Storm Is Coming
A storm is coming, and three lamps are not enough. We change one number in the wish: five.
> wish keeper : five lamps
Kubernetes lights two more.
> keeper one : one more : ok
+ keeper three : one more : ok
= keeper : wish 5, burning 5 : ok

# A New Colour, Without Darkness
The lamps should be green now. But the coast must not be dark, not even for a second.
> wish keeper : green
So they are changed one by one. A new lamp burns first, and only then an old one goes out.
> keeper one : green : ok
> keeper two : green : ok
> keeper three : green : ok
A ship looked all the time. Dark moments: zero.
> ship name : coast?
= ship : never dark : ok

# A Broken Delivery
Then new lamps are delivered, and they are broken. The first one cannot be lit.
> wish keeper : new lamps : bad
x keeper two : broken lamp
So Kubernetes does not touch the old ones. All five are still burning.
= one : still burning : ok
= three : still burning : ok
We take the wish back, and everything is as before.
> wish keeper : undo : ok
= keeper : wish 5, burning 5 : ok

# A Lamp That Is Stuck
One lamp stands there, but gives no light. From far away, it looks fine.
= two : no light : bad
But Kubernetes asks every second: are you all right? After three bad answers, it starts the lamp again.
> keeper two : are you all right?
> keeper two : start again : amber
= two : burning : ok
= keeper : wish 5, burning 5 : ok

# What to Remember ~
You write down the wish. Kubernetes compares it with what is really there, again and again, and repairs the difference.
> wish keeper : what I want : ok
> keeper one : what is missing : ok
Lamps come and go, so never keep anything important only inside one. And for a few programs on one computer, Docker Compose is simpler.
= keeper : wish = reality : ok
