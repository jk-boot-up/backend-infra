title CockroachDB
sub A hospital that must always have one doctor on duty.
node amin 0 0 👩‍⚕️ Dr. Amin
node berg 0 2 👨‍⚕️ Dr. Berg
node one 1.3 0 🖥️ Server 1
node two 1.3 2 🖥️ Server 2
node three 2.4 1 🖥️ Server 3

# The Night Shift ~
A hospital must always have at least one doctor on duty at night. The duty list lives in a database.
* amin berg
= amin : on duty : ok
= berg : on duty : ok
If the list is on one server, and that server breaks, nobody knows who is there.
* one
! one
CockroachDB looks like one ordinary database. But it is several servers, that keep copies, and agree on every change.
^ one
> one two : copy
+ one three : copy

# Three Servers, One List
Someone writes the list through server one.
> amin one : Dr. Amin, Dr. Berg
> one two : copy : ok
+ one three : copy : ok
And reads it through server two. It is the same list. You may talk to any server.
> berg two : who is on duty?
> two berg : Amin and Berg : ok

# Two Doctors Go Home
Now both doctors are tired. Doctor Amin looks: two on duty. So I can go.
> one amin : 2 on duty
= amin : so I can go
In the same second, Doctor Berg looks: two on duty. So I can go.
> two berg : 2 on duty
= berg : so I can go
Each of them is right. But together, nobody would be left. The database sees that, and refuses one of the changes.
> amin one : I go home : ok
x berg two : I go home
= berg : refused : bad

# Trying Again
The refused doctor simply looks again. Now there is only one on duty.
> two berg : 1 on duty : amber
= berg : so I must stay : ok
The rule was kept. Programs should always be ready for this: when a change is refused, look again, and try again.

# A Server Breaks
Then server three goes dark, without any warning.
! three
Two of three are left. That is still most of them, so they can go on. Doctor Cruz signs in through server one.
> amin one : Dr. Cruz signs in
> one two : agreed : ok
Read through server two, there are three doctors on the list. Nothing was lost.
> two berg : 3 doctors : ok

# What to Remember ~
Every change needs a yes from most of the servers. So writing takes a little longer than on one machine.
> one two : agree?
+ one three : agree?
> two one : yes : ok
With three servers, one may fail. With five servers, two may. That is the price, and the gift.
! three
= one : still working : ok
= two : still working : ok
