title RabbitMQ
sub One emergency number, and a post office that never drops a call.
node city 0 1 ☎️ Emergency number
node rabbit 1 1 🐰 RabbitMQ
node fire 2 0 🚒 Fire brigade
node med 2 1 🚑 Ambulance
node boss 2 2 🧑‍✈️ Supervisor

# One Number for Everything ~
A city has one emergency number. Calls must reach the fire brigade, the ambulance, or sometimes everyone.
> city fire : fire!
> city med : a broken leg!
What if a computer stops in the middle of a call? A lost message could cost a life.
! med
x city med : help!
RabbitMQ is a post office for programs. It reads the address, puts the message in the right box, and keeps it there, until somebody has dealt with it.
^ med
> city rabbit : a call
> rabbit fire : right box : ok

# The Right Box
Smoke in a kitchen. The address says: fire dot south.
> city rabbit : fire.south
> rabbit fire : smoke in a kitchen : ok
A broken leg. Medical dot north. That goes to the ambulance. And also to the north office, which wants to know about everything in the north.
> city rabbit : medical.north
> rabbit med : a broken leg : ok
+ rabbit boss : north office: a copy : ok

# Everybody Listen
A storm is coming. Now nobody wants to write three messages.
> city rabbit : storm warning
One message is enough. RabbitMQ puts a copy in every box.
> rabbit fire : storm warning : ok
+ rabbit med : storm warning : ok
+ rabbit boss : storm warning : ok

# Two Crews, One Queue
Three jobs arrive, and there are two crews: blue and red. Each takes one.
> city rabbit : 3 jobs
> rabbit fire : blue crew: job 1 : ok
+ rabbit med : red crew: job 2 : ok
The third job is not pushed onto a crew that is busy. It waits, until somebody is finished.
= rabbit : job 3 is waiting : amber

# The Computer Stops
In the middle of its job, the computer of the red crew stops.
= med : red crew: job 2
! med
It never said: done. So RabbitMQ gives the unfinished job to the blue crew.
= rabbit : job 2: not finished : amber
> rabbit fire : job 2, again : ok
> rabbit fire : job 3 : ok
Jobs left: none.
= rabbit : jobs left: 0 : ok

# A Call Nobody Can Handle
A caller speaks a language that nobody knows. The crew hands the call back.
> rabbit fire : unknown language
> fire rabbit : cannot help : bad
It comes again, and goes back again. Without a limit, this would never end.
> rabbit fire : again : amber
> fire rabbit : cannot help : bad
So after three tries, it goes to the desk of the supervisor. Now a human can look at it.
= rabbit : 3 tries, enough : amber
> rabbit boss : unknown language : ok

# Is It Safe?
The city sends a call. How does it know that the call has arrived?
> city rabbit : a call
RabbitMQ confirms it: I have it, and I have stored it. Only then may the city forget about it.
> rabbit city : I have it : ok
= city : now I can relax : ok

# The Wrong Address
Somebody orders two pizzas, at the emergency number.
> city rabbit : pizza.south : amber
There is no box for pizza. The message is not thrown away in silence. It goes back to the sender.
> rabbit city : no such box : bad

# What to Remember ~
RabbitMQ sorts messages into boxes, and keeps them until the work is really done.
> city rabbit : message
> rabbit fire : right box : ok
> fire rabbit : done : ok
After a failure, a message can arrive twice. So doing it twice must do no harm. And always limit the number of tries.
= rabbit : limit the tries : amber
