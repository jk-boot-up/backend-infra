title Prometheus
sub A laundry shop, a small meter, and an owner who wants to sleep.
node wash 0 1 🧺 Laundry shop
node prom 1 1 🔥 Prometheus
node owner 2 1 😴 The owner

# Many Machines, One Owner ~
A laundry shop has many washing machines, and one owner. He cannot stand next to all of them.
* wash owner
= owner : is all well?
So a small meter counts every wash. And Prometheus comes by every few seconds, and reads it.
> prom wash : numbers?
> wash prom : here : ok
It remembers all the numbers. Then it can answer questions, and it can wake the owner.
> prom owner : only when it matters

# The Meter
The meter is a simple page of text, with a name and a number on each line.
> prom wash : numbers?
> wash prom : machines running: 3
Labels tell the washes apart. Twenty big ones, and eighty small ones, all clean.
> wash prom : clean, big: 20
> wash prom : clean, small: 80

# Questions About Washing
How many washes were there? Prometheus adds up all the labels: one hundred.
> owner prom : all washes?
> prom owner : 100 : ok
And only the small ones? Eighty. Machines running right now? Three.
> owner prom : the small ones?
> prom owner : 80 : ok
> prom owner : 3 running : ok

# How Long Does a Wash Take?
An average can hide the slow ones. So the meter counts in groups: done within forty five minutes, within ninety, and so on.
> wash prom : within 45 min: 80 of 100
From that, Prometheus works out: nine out of ten washes are done within about seventy five minutes.
> prom owner : 9 of 10: about 75 min : ok

# The Alarm
At first, there is no alarm. Then five washes fail. That can happen. Nobody is woken up.
> wash prom : 5 failed : amber
= owner : still asleep : ok
But then, fifteen more fail. Now it is more than a small accident.
> wash prom : 15 more failed : bad
= prom : too many! : bad
> prom owner : washes fail! : bad
= owner : awake : amber

# Silence Is a Sign Too
In the end, the computer of the shop goes dark. A dead computer cannot send an alarm.
! wash
But Prometheus is the one who asks. And when nobody answers, that is a sign too.
x prom wash : numbers?
> prom owner : the shop is silent! : bad

# What to Remember ~
Prometheus asks your programs for numbers, again and again, and remembers them.
> prom wash : numbers?
> wash prom : here : ok
An alarm should be about something people feel, like failed washes. Not about every small number. Otherwise, soon nobody listens any more.
= owner : sleeps well : ok
