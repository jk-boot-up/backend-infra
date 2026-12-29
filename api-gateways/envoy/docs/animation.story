title Envoy
sub Train times for travellers, and a careful messenger in between.
node people 0 1 🧳 Travellers
node envoy 1 1 📨 Envoy
node old 2 0 🚆 Current version
node new 2 2 ✨ New version
node table 3 1 🕰️ Timetable computer

# A Nervous Team ~
An app shows train times. The team has written a new version, and is a little afraid of it.
* people old new
Behind the app is an old timetable computer. Sometimes it stumbles, and sometimes it falls asleep.
* table
= table : old and tired : amber
Envoy stands in between. It is a careful messenger, that knows what to do when things go wrong.
> people envoy : next train?
> envoy old : next train?

# One in Ten
The new version should meet only a few travellers first. If it has a mistake, only a few will see it.
> people envoy : 1000 travellers
Envoy sends about nine in ten to the current version, and one in ten to the new one.
> envoy old : about 900
+ envoy new : about 100 : ok
This careful start is called a canary release. The exact number changes a little each time, because every traveller is a roll of the dice.
= new : about 1 in 10 : ok

# The Testers
But the team wants to see the new version every time. One in ten is no good for testing.
= people : now the team
So their requests carry a small mark. Envoy sees the mark, and always chooses the new version.
> people envoy : marked: tester
> envoy new : tester : ok
Twenty looks, and twenty times the new version.
= new : 20 of 20 : ok

# It Stumbles
Now the timetable computer stumbles. It answers with an error.
> envoy table : next train?
> table envoy : error : bad
Envoy does not give up at once. It simply asks again.
> envoy table : again : amber
> table envoy : error : bad
The third time works. The traveller only sees the answer: nine fifteen. Three requests, and nobody noticed.
> envoy table : again : amber
> table envoy : 9:15 : ok
> envoy people : 9:15 : ok

# It Falls Asleep
Falling asleep is worse than an error. The traveller waits, and waits.
> people envoy : next train?
> envoy table : next train?
= table : 5 seconds... : bad
So Envoy has a time limit. After about one second, it stops waiting, and says so honestly.
= envoy : time is up : amber
> envoy people : sorry, too slow : amber
A quick "sorry" is better than a long silence.

# It Is Really Ill
There are two timetable servers. One of them now fails every time.
= table : one of two is ill : bad
Asking it again and again helps nobody. So after three failures, Envoy leaves it out for a minute.
> envoy table : fails 3 times : bad
= envoy : left out for a minute : amber
The next twenty travellers all get a good answer, from the healthy one.
> envoy table : only the healthy one
> envoy people : 20 good answers : ok

# What Happened?
Envoy has also been counting. How often did it try again? How often was the time up?
= envoy : counting everything : ok
The team can look at these numbers, and learn that the old computer needs help, before the travellers complain.
> envoy people : tried again, time limits

# What to Remember ~
Envoy tries again, gives up in time, and shows a new version to a few people first.
> people envoy : question
> envoy new : a few first : ok
One warning. If a server is overloaded, trying again makes it worse. So limit the tries, and always set a time limit.
> envoy table : again?
= envoy : few tries, a time limit : ok
