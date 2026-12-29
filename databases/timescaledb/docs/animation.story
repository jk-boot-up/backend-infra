title TimescaleDB
sub A greenhouse, and a table that never stops growing.
node rooms 0 1 🌡️ Four rooms
node scale 1 1 🐯 TimescaleDB
node days 2 0 📅 One piece per day
node hours 2 2 📊 Hourly averages
node gardener 1 2.2 👩‍🌾 Gardener

# A Greenhouse ~
A greenhouse measures its temperature every minute, in four rooms.
> rooms scale : 21 degrees
> rooms scale : 22 degrees
After a month, that is a very long table. After a year, it fills the disk.
= scale : longer and longer : bad
TimescaleDB is PostgreSQL, with special tables for measurements that never stop coming.
= scale : made for this : ok

# A Month of Measurements
In one month, more than a hundred and seventy thousand measurements arrive.
> rooms scale : 172,800 numbers
You see one table. But inside, it is cut into pieces, one for each day. Thirty days, thirty pieces.
> scale days : cut by day : ok
= days : 30 pieces : ok

# An Average for Each Day
The gardener wants one line for each day: the average, and the hottest moment.
> gardener scale : day by day?
The database puts the minutes into buckets, one bucket for each day. Average, about twenty five. Hottest, twenty nine and a half.
> days scale : buckets
> scale gardener : 25.25 and 29.5 : ok

# One Day Only
What happened on June fifteenth?
> gardener scale : June 15?
Only the piece for that day is opened. The other twenty nine stay closed. So it does not matter how old the table gets.
> scale days : open 1 piece : ok
= days : 1 opened, 29 closed : ok

# Averages That Are Always Ready
The gardener looks at hourly averages all the time. So they are worked out ahead, and stored.
> scale hours : work out
= hours : 2880 averages : ok
Then a heater fails on June tenth, and some numbers change. Only that one day is worked out again.
> rooms scale : June 10 changed : amber
> scale hours : only June 10 : ok

# Packing Old Days Away
Old days are seldom read. So they are packed tightly, and need less than half of the space.
> scale days : pack the old ones
= days : less than half the space : ok
And you can still ask. What was the hottest moment on June second? Twenty nine and a half.
> gardener scale : hottest, June 2?
> scale gardener : 29.5 : ok

# Forgetting on Purpose
After a while, nobody needs every minute any more. Three weeks are dropped, in a single step.
> scale days : drop 3 weeks : amber
= days : 9 pieces left : ok
But the hourly averages of those weeks are still there. The gardener keeps the big picture, and the disk stays free.
= hours : still there : ok
> hours gardener : the averages : ok

# What to Remember ~
Cut the table by time, and old data can go in one piece. Deleting row by row would be slow.
> scale days : drop a piece : ok
And everything from PostgreSQL still works here. You do not have to learn a new language.
> gardener scale : ordinary SQL : ok
