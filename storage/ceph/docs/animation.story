title Ceph
sub A seed bank whose three storerooms look after each other.
node keeper 0 1 🧑‍🌾 Seed keeper
node ceph 1 1 🐙 Ceph
node a 2 0 🏚️ Storeroom 1
node b 2 1 🏚️ Storeroom 2
node c 2 2 🏚️ Storeroom 3

# A Seed Bank ~
A seed bank keeps a record of every plant in the world. It must not lose a single one.
* keeper
Disks break. With one disk, you might be lucky. With a thousand, one is always broken.
= keeper : one is always broken : bad
Ceph makes many ordinary disks look like one big, safe one. It keeps several copies, and repairs itself.
> keeper ceph : a record
> ceph a : copy
+ ceph b : copy
+ ceph c : copy

# Three Storerooms
Three storerooms are open. Every record is kept three times.
> keeper ceph : a record
> ceph a : copy : ok
+ ceph b : copy : ok
+ ceph c : copy : ok
The keeper does not think about that. For him, it is just one place.
= ceph : 3 rooms, 3 copies : ok

# Where Is the Wheat?
Where is the wheat? There is no big list to look it up in. Such a list could get lost.
> keeper ceph : wheat?
Instead, the rooms are worked out from the name. The same name always leads to the same rooms. Anybody can do the sum.
= ceph : worked out from the name : ok
> ceph a : wheat : ok
+ ceph b : wheat : ok
+ ceph c : wheat : ok

# One Room Is Locked
Now one room is locked. Two copies are left.
! c
The wheat can still be read: eight thousand seeds.
> a ceph : wheat
> ceph keeper : wheat, 8000 seeds : ok
And new seeds still come in. Maize, three thousand.
> keeper ceph : maize, 3000 seeds
> ceph a : maize : ok
+ ceph b : maize : ok

# The Room Is Open Again
The room opens again. But it missed the maize.
^ c
= c : no maize here : amber
Ceph sees that, and brings the missing copy by itself. Now there are three again.
> a c : maize : ok
= c : maize : ok
= ceph : 3 copies again : ok

# Two Rooms Are Locked
This time, two rooms are locked. Only one copy could be written.
! b c
One copy is not safe enough. So Ceph waits. It would rather be slow, than lose something.
x keeper ceph : new seeds
= ceph : waiting : amber
The rooms open again, and work goes on. The wheat is still there.
^ b c
> ceph keeper : wheat, 8000 seeds : ok

# The Front Counter
Visitors do not want to learn how Ceph works. So there is a counter, that speaks the language of Amazon S three.
> keeper ceph : sunflower.txt : ok
> ceph keeper : a photo of a sunflower : ok
Many programs already know that language, so they can use Ceph without a change.
= ceph : speaks S3 : ok

# What to Remember ~
Ceph keeps several copies, finds them by calculation, and repairs itself.
> ceph a : copy : ok
+ ceph b : copy : ok
+ ceph c : copy : ok
It is powerful, and needs several machines, and people who know it. And three copies do not help, if you delete something by mistake. You still need backups.
= keeper : backups too : amber
