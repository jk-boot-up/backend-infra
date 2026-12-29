title Ehcache
sub A travel money desk, with a small drawer and a big cabinet.
node people 0 1 🧳 Customers
node desk 1 1 💶 Money desk
node drawer 2 0 🗄️ Drawer (memory)
node cabinet 2 2 🚪 Cabinet (disk)
node office 3 1 🏢 Head office

# A Desk at the Station ~
A small desk at a train station changes money. Customers want to know today's rate.
> people desk : what is the rate?
Head office knows, but it answers slowly.
> desk office : what is the rate?
= office : slow... : amber
So the desk keeps the answers. A few in the drawer, close at hand, and more in a cabinet. Ehcache is both: memory, and a file on disk.
> desk drawer : keep it : ok
+ desk cabinet : keep it : ok

# The First Customer
The first customer asks. The drawer is empty, so the desk asks head office: one euro is one dollar ten.
> people desk : customer 1
> desk office : rate?
> office desk : 1.10
> desk drawer : 1.10 : ok
Customers two and three get the answer from the drawer. Only one question to head office.
> drawer desk : 1.10 : ok
> desk people : 1.10 : ok
= office : asked once : ok

# A Rate Runs Out
A rate is only good for a while. The desk uses it for ten minutes.
= drawer : 1.10, for 10 minutes
After nine minutes, it is still fine.
> drawer desk : 1.10 : ok
After eleven minutes, it has run out. The desk asks again, and the rate has changed.
= drawer : run out : amber
> desk office : rate?
> desk drawer : 1.12 : ok

# Head Office Sends a New Rate
Now the desk has news of its own: a new rate, one fifteen. It must be written in two places, and one is easily forgotten.
= desk : new rate: 1.15
Ehcache can do both in one go. The desk writes once, into the cache, and the cache passes it on.
> desk drawer : 1.15 : ok
> drawer office : 1.15 : ok
Now both say the same. This is called write-through.
= drawer : 1.15 : ok
= office : 1.15 : ok

# The Drawer Is Small
There is only room for five slips of paper in this drawer. The desk puts in twelve.
> desk drawer : 12 slips
So seven must go. Slips that nobody has used for a while are thrown out first.
= drawer : 5 stay, 7 thrown out : amber
A cache may forget. That is allowed, because head office still knows.
= office : still knows all : ok

# Closing Time
In the evening, the rate is in both places: on the counter, and in the cabinet.
= drawer : 1.15 : ok
= cabinet : 1.15 : ok
The desk closes. Overnight, the memory is emptied.
! drawer
= drawer : empty : bad
In the morning, the cabinet still has it. The desk can start at once, without asking head office.
> cabinet desk : 1.15 : ok

# What to Remember ~
Ehcache keeps answers in fast memory, and can put more of them on disk, where they survive a normal restart.
> desk drawer : fast
+ desk cabinet : survives a restart : ok
But it is a cache, not a database. After a crash, it may throw the file away, and start empty. So the real data must live somewhere else.
= office : the real data : ok
