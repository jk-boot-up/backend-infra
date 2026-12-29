title Debezium
sub An old till that nobody dares to touch, and a website that wants to know everything.
node till 0 1 🧮 Old till
node db 1 1 🗃️ Database
node diary 1 2.3 📓 Its own diary
node deb 2 2.3 👂 Debezium
node web 2 1 🌐 Website

# Nobody Dares to Touch It ~
A second-hand shop has an old till program. It works, and nobody dares to change it. It writes to a database.
> till db : lamp, 20
The website should show what is for sale, the moment it changes. It could ask every minute: anything new?
> web db : anything new?
> web db : anything new?
That is slow. And it never notices what was deleted. But every database writes a diary for itself. Debezium reads that diary, and tells others.
> db diary : every change
> diary deb : reads along : ok
> deb web : news : ok

# What Is Already There
When Debezium starts, the shop is already full. So first, it takes a picture of what is there.
> db deb : what is there now
> deb web : bicycle, 80 : ok
> deb web : radio, 15 : ok
Now the website knows the beginning.
= web : bicycle, radio : ok

# Something Is Sold
A new lamp comes in, for twenty.
> till db : lamp, 20
> db diary : new
> deb web : new: lamp, 20 : ok
The bicycle gets cheaper. Debezium tells both: what it was before, and what it is now.
> till db : bicycle: 70
> deb web : bicycle: 80 to 70 : ok
And then it is sold.
> till db : bicycle: sold
> deb web : bicycle: sold : ok

# Something Is Thrown Away
The old radio is thrown away. The row is simply gone.
> till db : delete the radio
By asking, you would never see it. But the diary has it.
> db diary : radio: gone
> deb web : gone: radio : ok

# "Never Mind"
Somebody types: mistake. And then: undo.
> till db : mistake : amber
> till db : undo : amber
The website never hears about it, because it was never finished. Only the next thing arrives: a mirror.
> till db : mirror, 35
> deb web : new: mirror, 35 : ok

# The Website Takes a Nap
The website is switched off for a while. In the meantime, two things change.
! web
> till db : lamp: sold
> till db : chess set, 12
Debezium remembers how far the website has read. So when it is back, it gets both, and nothing is missing.
^ web
> deb web : lamp: sold : ok
> deb web : new: chess set : ok

# What to Remember ~
Debezium reads the diary of the database. The old program does not even know.
> till db : as always
> diary deb : reads along : ok
> deb web : news : ok
If you switch Debezium off for good, tell the database. Otherwise, it keeps its diary for ever, and the disk fills up.
= diary : grows and grows : bad
