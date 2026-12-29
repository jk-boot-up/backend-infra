title MinIO
sub A small town keeps its old maps for a hundred years, at home.
node town 0 0 🏛️ Town archive
node mayor 0 2 🎩 The mayor
node minio 1 1 🦩 MinIO
node citizen 2 0 🧑 Citizens
node school 2 2 🧒 School

# A Hundred Years ~
A small town must keep its old maps and papers for a hundred years.
* town
By law, they may not leave the town. So a cloud, somewhere far away, is out of the question.
= town : must stay here : amber
MinIO gives you storage that speaks the same language as Amazon S three. But it runs on your own computers.
> town minio : maps and papers : ok

# The First Map
Two maps go into the archive. The harbour, in seventeen twenty, and the railway.
> town minio : 1720/harbour.txt
> town minio : 1850/railway.txt
Each has a name, and comes back by that name.
> town minio : 1720/harbour.txt?
> minio town : the harbour in 1720 : ok

# Maps for Everybody
A citizen wants to see a map. But everything is closed at first.
x citizen minio : a map, please
The town opens the maps for everybody. Only the maps.
> town minio : maps: public : ok
> citizen minio : a map, please
> minio citizen : the harbour in 1720 : ok
The papers of the council stay closed.
x citizen minio : council papers

# Papers Nobody Can Change
There is a contract about the bridge. The mayor has all the rights, and wants to remove it.
x mayor minio : remove the contract
Refused. It is locked for ten years, even for the mayor.
= minio : locked for 10 years : ok
Somebody writes a new contract over it. That only adds a new version. The first one is still there: the bridge belongs to the town.
> mayor minio : a new contract : amber
= minio : the first is still there : ok

# The School Brings Its Drawings
A school wants to hand in drawings. It has no account. So the town gives it a special link.
> town minio : make a link
> minio school : link for one drawing : ok
> school minio : our town, class 3 : ok
The link is good for exactly one name. For another name, it does not work.
x school minio : another name

# Moving House
One day, the town may want another storage. How much must change in the program?
= town : what if we move?
It only knows an address, a name, a password, and the language of S three. So a new address is enough. The archive is where we left it.
= minio : the language is S3 : ok
> town minio : same program : ok

# What to Remember ~
A lock protects against people. It does not protect against fire. So keep a copy in another place.
= minio : a copy elsewhere : amber
And look at who stands behind a tool. The company behind MinIO has stopped working on the free edition, and others now keep it alive. Because the language is S three, you can always move on.
= town : free to move : ok
