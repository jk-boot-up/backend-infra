title Loki
sub A night train, a cold coach, and many small diaries.
node heat 0 0 🔥 Heating
node doors 0 1 🚪 Doors
node kitchen 0 2 🫖 Kitchen and staff
node loki 1 1 📚 Loki
node you 2 1 🕵️ Day team

# A Cold Night ~
A night train has many computers. Doors, heating, kitchen. Each of them writes a diary, called a log.
* heat doors kitchen
In the morning, a passenger complains: it was so cold in coach seven!
= you : what happened? : bad
Nobody wants to walk through the train, and read every diary. Loki collects them all in one place.
> heat loki : diary
+ doors loki : diary
+ kitchen loki : diary

# All Diaries in One Place
Fifty six lines arrive, from five computers.
> heat loki : 50 lines
+ doors loki : 2 lines
+ kitchen loki : the rest
Loki does not sort every word. It only puts a few labels on each diary, such as: this is from the doors. That keeps it small and cheap.
= loki : 56 lines, few labels : ok

# One Computer's Diary
Let's begin with the doors. We ask for that one label.
> you loki : the doors?
Two lines. Doors closed. And then: window does not close. Interesting.
> loki you : doors closed
> loki you : window does not close : amber

# Looking for a Word
Did anyone else write about a window? Loki searches for the word in all diaries.
> you loki : "window", anywhere?
Only one line. So there was only one open window.
> loki you : 1 line : ok

# The Cold Coach
Now the heating. It wrote three warnings. We only want coaches that were colder than fifteen degrees.
> you loki : colder than 15?
> loki you : coach 7, 3 times : bad
It is coach seven, all three times. The passenger was right.
= heat : coach 7 was cold : bad

# Counting Instead of Reading
Loki can also count. Which computer wrote the most?
> you loki : lines per program?
The heating, with fifty lines. A program that suddenly writes a lot is often the one in trouble.
> loki you : heating: 50 : amber
> loki you : all others: 1 or 2

# Following One Passenger's Call
The passenger rang the bell. That call has a number, and every computer wrote the same number down.
> you loki : call c-81?
> loki you : passenger rings
> loki you : hot tea for coach 7
> loki you : tea and a blanket : ok
So we can read the whole story. The window was open, the coach got cold, and the staff was kind.
= doors : the window : bad
= heat : got cold : amber
= kitchen : tea and a blanket : ok

# What to Remember ~
Loki keeps all diaries in one place, and sorts them only by a few labels.
> heat loki : diary, with a label : ok
A label should have few different values. A request number belongs in the line. And never write passwords in a diary, because it is copied everywhere.
= loki : no secrets, please : amber
