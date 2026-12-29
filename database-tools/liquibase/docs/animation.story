title Liquibase
sub A railway museum with several branches, and one list of changes.
node nora 0 0 👩‍🔧 Nora
node tom 0 2 👨‍🔧 Tom
node list 1 1 📜 List of changes
node main 2 0 🚂 Main museum
node other 2 1 🏛️ Other museums
node school 2 2 🎓 Training room

# Look Before You Leap
A railway museum keeps its trains in a database. Nora has written a list of changes. But before anything happens, she wants to see the plan.
> nora list : show me the plan
> list nora : create table train... : ok
Nothing has changed yet. The museum has not even been touched.
= main : still empty

# One List of Changes
The plan looks good, so she lets it run. Every change has a name, and the name of the person who wrote it.
> list main : trains, by Nora : ok
> list main : visitors, by Nora : ok
> list main : weight, by Tom : ok
> list main : green engine, by Nora : ok
Liquibase writes all of this in a book. The next time, it does only what is still missing.
= main : 4 changes in the book : ok

# Go Back
Something is wrong with the green engine. So go one step back, and it is gone.
> list main : back: green engine : amber
One more step, and the column for the weight is gone too. For simple changes, Liquibase knows the way back by itself.
> list main : back: weight : amber
For the others, you write it down yourself. And then forward again.
> list main : weight, green engine : ok
= main : all there again : ok

# One List, Many Databases
The other museums use databases from other makers. And each of them speaks a slightly different language.
= other : a different language : amber
In the list, there is only: a number that counts up by itself. Liquibase says it in the right words for each one.
> list main : generated as identity : ok
> list other : auto_increment : ok
So one list is enough for all.

# Only for Practice
In the training room, Tom needs a toy train to practise with. But it must never appear in the real museum.
* tom school
> tom list : toy train, only for practice
So this change carries a label. It is only carried out where people practise.
> list school : toy train : ok
> list main : no toys here : ok

# Somebody Was Here Before
In one museum, somebody has already made the table for visitors, by hand. Making it again would fail.
= other : visitors: already there : amber
So the change asks first: is it there? If yes, just make a tick, and leave it alone.
> list other : is it there?
> other list : yes
= other : ticked, nothing broken : ok

# Two at the Same Time
Two copies of the program start in the same moment. Both want to carry out the list.
> nora main : start
+ tom main : start
So the first one hangs a sign on the door: please wait. The second one waits, and then finds everything done.
= main : locked, please wait : amber
> list main : by the first one : ok
= main : green engine: only once : ok

# What to Remember ~
One list for all your databases. You can look at the plan first, and for many changes, you can go back.
> nora list : a new change
> list main : ok : ok
+ list other : ok : ok
But going back does not bring lost data back. So test your changes in the training room first.
> list school : try it here first : amber
