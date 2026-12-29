title HAProxy
sub A zoo with several tills, and a doorman who never looks away.
node family 0 0 👨‍👩‍👧 Visitors
node pusher 0 2 😤 One in a hurry
node door 1 1 🎩 HAProxy, doorman
node one 2 0 🎟️ Till 1
node two 2 1 🎟️ Till 2
node three 2 2 🎟️ Till 3
node kids 3 1 🎈 Children's window

# A Busy Morning ~
A zoo sells tickets at three tills. If everybody runs to the first one, two cashiers have nothing to do.
* family one two three
> family one : everybody!
= one : a long line : bad
So there is a doorman. He sends each visitor to a till. In front of real servers, this doorman is called a load balancer, and ours is HAProxy.
> family door : hello
> door two : this way : ok

# The Doorman
Nine visitors come. The doorman sends them round in turn: one, two, three, and again.
> family door : 9 visitors
> door one : 3
+ door two : 3
+ door three : 3
Three visitors for each till. Nobody waits longer than the others.
= one : 3 visitors : ok
= two : 3 visitors : ok
= three : 3 visitors : ok

# A Till Closes Without a Word
Suddenly till three stops working. Nobody told the doorman.
! three
But he never stops looking. Every moment, he asks each till: are you still open?
> door three : are you open?
= door : till 3 is gone : amber
So the next ten visitors go to tills one and two. And when till three is back, he notices that too.
> door one : 5 : ok
+ door two : 5 : ok
^ three
= three : open again : ok

# "You Were at Till 2"
A family put tickets in a basket at till two. They go to look at the monkeys, and come back.
> family door : we are back
At till one, nobody would know their basket. So the doorman gave them a little note, that says till two.
= family : note: till 2 : ok
> door two : your basket is here : ok
They come back ten times, and ten times they go to till two. For a website, this note is a cookie.
= two : 10 of 10 : ok

# Closing a Till Politely
The cashier at till two wants a break. Closing the window at once would be rude, because the family is not finished.
= two : wants to close : amber
So the doorman sends no new visitors there. Ten new ones go to the other tills.
> door one : 5 new
+ door three : 5 new
But the family with the basket may still finish. This way, a server can be repaired, and nobody notices.
> door two : the family : ok

# The Children's Door
Some visitors want something special. This one asks for balloons.
> family door : /children/balloons
The doorman reads the address. Everything that starts with children goes to the children's window.
> door kids : balloons : ok

# Pushing In
Then comes somebody in a great hurry, who asks twenty times at once.
> pusher door : 20 times! : bad
The doorman answers five times, and then says: too many, please slow down. Fifteen are sent away.
= pusher : 5 served, 15 sent away : bad
Everybody else is still welcome.
> family door : one ticket, please
> door one : of course : ok

# What to Remember ~
HAProxy shares the visitors between many servers, and watches those servers all the time.
> family door : visitor
> door one : to a healthy one : ok
The check should test what the server really needs. But keep it small and cheap, because it never stops.
> door two : are you well?
+ door three : are you well?
