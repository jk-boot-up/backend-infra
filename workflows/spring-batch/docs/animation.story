title Spring Batch
sub A thousand water bills in one night, and exactly one for every house.
node file 0 1 📄 1000 readings
node job 1 1 🌙 Night job
node bills 2 1 🗄️ Bills
node log 1 2 📒 Log book
node aside 2 2 🗑️ Put aside

# Pile by Pile
A village waterworks has a thousand meter readings. Every night job reads one line, works out the price, and writes a bill.
> file job : readings
But it does not save every single bill, and also not all thousand at once. It works in piles of one hundred.
> job bills : pile 1: 100 : ok
> job bills : pile 2: 100 : ok
> job bills : ...10 piles : ok
= bills : 1000 bills : ok

# Never Twice
The next morning, somebody starts January again, by mistake. Every house would get two bills.
> file job : January again? : amber
But the job looks in its log book. January is complete. So it refuses.
* log
> log job : January: complete
= job : refused : ok
= bills : still 1000 : ok

# The Power Fails
In February, the power fails in the middle of the night. Just at house six hundred and fifty.
> job bills : piles 1 to 6 : ok
> job log : 6 piles done
! job
Six piles are safe. The seventh was only half done, so it does not count at all.
= bills : 600, no half pile : amber

# Carry On After Breakfast
In the morning, somebody simply starts February again. The job reads in the log book where it was.
^ job
> log job : 6 piles done
It does not begin from the start. It reads only the last four hundred lines.
> file job : from line 601
> job bills : 4 more piles : ok
= bills : 1000, none twice : ok

# Lines Nobody Can Read
In March, somebody has spilled coffee on three lines. It would be silly to stop everything for that. So the job puts them aside, and goes on.
* aside
> job aside : 3 lines : amber
> job bills : 997 bills : ok
But in April, forty lines cannot be read. That is no longer bad luck. Something is really wrong, so the job stops.
> job aside : more than 5! : bad
= job : stopped : bad

# An Empty Pen
Sometimes, a problem is over in a moment. The pen is empty, or the database is busy for a second.
x job bills : pile 1
x job bills : pile 1
So the job tries the same pile again. The third time, it works, and nobody has to get up at night.
> job bills : pile 1 : ok
= bills : 1000 bills : ok

# The Log Book
At the end of the year, everything can be read in the log book. January was started once. February twice, and then it was complete. April failed.
> log job : January: complete : ok
> log job : February: 2 starts, complete : ok
> log job : April: failed : bad
With this book, you never have to guess what happened at night.

# What to Remember ~
For a lot of data, work in piles, and write down how far you are.
> file job : a pile
> job bills : a pile : ok
> job log : done : ok
Then a failure costs you one pile, and not the whole night. And every house gets exactly one bill.
