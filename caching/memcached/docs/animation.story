title Memcached
sub A recipe website, and one page that everybody wants.
node readers 0 1 👩‍🍳 Readers
node site 1 1 🌐 Recipe website
node db 1 2.2 🗃️ Database
node m1 2 0 🧊 Memcached 1
node m2 2 1.1 🧊 Memcached 2
node m3 2 2.2 🧊 Memcached 3

# Pancakes for Everyone ~
A recipe website has one page that everyone wants: the pancakes.
> readers site : pancakes!
To build that page, the site asks the database many questions. For every single reader.
> site db : ingredients?
> site db : steps? photos?
= db : tired : bad
So it keeps the finished page in Memcached. That does one simple thing: it keeps values in memory, under a name.
> site m1 : finished page : ok

# The Pancake Page
Reader one comes. The page is not there yet, so this is a miss. The site builds it, and stores it.
> readers site : reader 1
> site db : build the page
> site m1 : pancake page : ok
Readers two and three get the finished page. Those are hits.
> readers site : readers 2 and 3
> m1 site : ready : ok
> site readers : pancakes : ok

# Many Pages in One Question
A menu needs four pages. Asking four times means four trips.
> site m1 : 1, 2, 3, 4?
Memcached answers for all four in one trip. Three are ready, so only one has to be built.
> m1 site : 3 are ready : ok
> site db : build the last one

# Counting Readers
The site counts its readers. A thousand come at once.
> readers site : 1000 readers
Memcached does the adding itself, one after another. So nobody is lost, and the counter says one thousand.
> site m1 : add 1, 1000 times
= m1 : 1000 : ok

# Two Editors, One Recipe
Kim and Jo both open the same recipe. It says: two eggs.
> m1 site : 2 eggs, version A
Kim saves three eggs.
> site m1 : Kim: 3 eggs : ok
= m1 : 3 eggs, version B : ok
Jo still has the old text, and would wipe out Kim's change. But Memcached sees the old version mark, and refuses.
x site m1 : Jo: 2 eggs, salt
= site : Jo must read it again : amber

# Yesterday's Special
Today's special is tomato soup. Tomorrow, nobody should see it.
> site m1 : tomato soup, for a day
So the page gets a time limit. When it is over, the page is gone, all by itself.
= m1 : nothing there : amber

# Three Servers
One server becomes too small, so now there are three. Three hundred pages are stored.
* m2 m3
The website works out from the name which server holds a page. The servers do not even know each other.
> site m1 : a share
+ site m2 : a share
+ site m3 : a share
All three hundred pages are found.
= site : found 300 : ok

# One Server Stops
Then one server stops. Its pages are gone, because Memcached makes no copies.
! m2
= site : some are missing : bad
Most pages are still there. The missing ones are simply built again.
> site db : build the missing ones
> site m1 : again : ok
+ site m3 : again : ok
And all three hundred are found once more. For a while, the database had more work.
= site : found 300 : ok

# What to Remember ~
Memcached does one thing: it keeps values in memory, and forgets them when it must.
> site m1 : keep this
> m1 site : here it is : ok
No disk, no copies, no special types. That is its strength, because there is very little to go wrong. If you need more, look at Redis or Valkey.
= m1 : simple on purpose : ok
