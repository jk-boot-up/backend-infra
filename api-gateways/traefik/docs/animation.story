title Traefik
sub An office tower, and a receptionist who notices every change.
node guest 0 1 🚶 Visitor
node desk 1 1 🛎️ Traefik, reception
node book 1 0 📁 Folder of rules
node bank 2 0 🏦 The bank
node studio 2 1 🎨 The studio
node fresh 2 2 🛋️ The new studio

# An Office Tower ~
In an office tower, companies move in and out all the time. The receptionist must always know who sits where.
* guest bank
> guest desk : where is the bank?
Most receptionists would need a new list, and a restart, for every change. Traefik watches a folder, and notices changes by itself.
> book desk : a rule changed : ok

# Who Are You Visiting?
A visitor asks for bank dot tower. The receptionist knows it, and shows the way.
> guest desk : bank.tower
> desk bank : a visitor : ok
Another asks for studio dot tower. Nobody here by that name. That is the famous four hundred and four.
> guest desk : studio.tower
> desk guest : 404 : bad

# A Company Moves In
Now a studio rents a room. One small file is added to the folder.
* studio
> book desk : new: studio.tower : ok
Nothing is restarted. A moment later, the same question finds the studio.
> guest desk : studio.tower
> desk studio : a visitor : ok

# "Third Floor, Please"
A visitor asks for coffee, on the third floor. But the studio does not think in floors. It only knows coffee.
> guest desk : /third-floor/coffee
So the receptionist takes the floor away, and passes on the rest.
> desk studio : /coffee : ok

# The Guard
The bank wants a guard at its door. Without a password, nobody gets in.
> guest desk : bank.tower
> desk guest : password? 401 : bad
With the password, the door opens. The bank's own program did not have to change at all.
> guest desk : with password : ok
> desk bank : a visitor : ok

# New Furniture for Some
The studio has a second room, with new furniture. It wants to try it on a few guests first.
* fresh
> guest desk : 40 visitors
So one in four goes to the new room. Ten see the new one, thirty the old one.
> desk studio : 30
+ desk fresh : 10 : ok

# A Company Moves Out
Then the studio moves out. Its file is deleted.
> book desk : gone: studio.tower : amber
- studio fresh
At once, the receptionist says: nobody here by that name.
> guest desk : studio.tower
> desk guest : 404 : bad
And the bank never noticed anything.
> desk bank : a visitor : ok

# What to Remember ~
Traefik is a front door that keeps itself up to date, when the programs behind it come and go.
> book desk : a change
= desk : up to date : ok
It can also watch Docker, and find new programs there. But whoever can read Docker can control the whole computer. So give that away with care.
= desk : careful with Docker access : amber
