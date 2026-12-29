title Docker Compose
sub A corner café, written down on one sheet of paper.
node paper 0 1 📄 compose.yaml
node till 1 0 💶 Till
node kitchen 1 2 🍲 Kitchen
node waiter 2 1 🤵 Waiters
node guest 2 0 🙋 Guests
node book 2 2.2 📖 Guest book

# Every Morning the Same ~
A corner café has a kitchen, waiters, and a till. Each of them is one container.
* till kitchen waiter
Every morning, somebody must remember what to switch on, in which order, and with which settings.
= till : with which menu? : bad
= kitchen : before or after? : bad
So they write it all down, on one sheet of paper. That is Docker Compose.
* paper
= paper : the whole café : ok

# One File, One Command
One command: up. Compose reads the paper, and starts everything.
> paper kitchen : start : ok
+ paper till : start : ok
+ paper waiter : start : ok
Kitchen, till, waiter. The café is open.
= kitchen : open : ok
= till : open : ok
= waiter : open : ok

# Who Waits for Whom?
The stove needs two seconds, until the soup is hot. If the till opened first, guests would order, and get nothing.
> paper kitchen : start
= kitchen : warming up... : amber
So the kitchen has a health check: is the soup ready? The till waits, until the answer is yes.
> till kitchen : ready?
= kitchen : hot soup : ok
= till : now I open too : ok
Started is not the same as ready. That is the most common mistake.

# Calling by Name
The till needs the kitchen. It does not know any address. It simply calls: kitchen.
> till kitchen : kitchen? : ok
And the kitchen answers: hot soup. Each name on the paper works like this.
> kitchen till : hot soup : ok

# Only One Door to the Street
Guests come in through one door, at the till. There, they read the menu.
> guest till : the menu?
> till guest : soup : ok
The kitchen has no door to the street at all. Only the others inside can reach it. What nobody can reach, nobody can break.
x guest kitchen : hello?
= kitchen : 0 doors : ok

# Lunch Time
At lunch time, one waiter is not enough. So: three waiters, please.
> paper waiter : three, please
= waiter : 3 waiters : ok
They all share one name. Behind the name waiter, there are now three addresses.
> till waiter : waiter! : ok

# A New Menu
Now there is cake too. Only the till shows the menu.
> paper till : soup and cake
Compose compares the paper with what is running. It replaces the till, and nothing else. The kitchen never stopped cooking.
= till : replaced: soup and cake : ok
= kitchen : still cooking : ok

# A Waiter Faints
It is hot, and one waiter faints.
! waiter
On the paper, it says: if somebody faints, help them up. So he is back after a moment.
> paper waiter : up you get : amber
^ waiter
= waiter : back again : ok

# Closing Time
In the evening, again one command: down. Everything is tidied away.
> till book : lovely cake : ok
> paper till : down
! till kitchen waiter
But the guest book is kept, because it is a volume. The next morning, it is all still in there.
^ till kitchen waiter
> book till : lovely cake : ok

# What to Remember ~
One file describes everything that belongs together. One command starts it, changes it, and stops it.
> paper kitchen : as written : ok
+ paper till : as written : ok
+ paper waiter : as written : ok
But it is all on one computer. If that one fails, the café is closed. For more than one computer, there is Kubernetes.
= paper : one computer only : amber
