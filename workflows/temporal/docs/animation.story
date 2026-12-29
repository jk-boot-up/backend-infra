title Temporal
sub An old violin, a repair that takes weeks, and people who come and go.
node customer 0 1 🎼 Customer
node temporal 1 1 📖 Temporal
node anna 2 0 👩‍🔧 Anna
node ben 2 2 👨‍🔧 Ben
node glue 1 2 🧴 Glue shop

# A Job That Takes Weeks
A customer brings an old violin. The repair will take weeks. It has many steps, and Temporal keeps a book about it.
> customer temporal : a violin from 1890
> temporal anna : take it apart
> anna temporal : done : ok
> temporal anna : order the strings
> anna temporal : done : ok
Anna does the work. But where we are, that is written in the book.
= temporal : 2 steps done : ok

# How Far Is It
The customer calls, and asks how it is going. The answer comes at once, and nobody has to stop working.
> customer temporal : how far is it?
> temporal customer : we are waiting for your yes : ok

# The Workshop Closes
In the evening, Anna goes home. Nobody is at the bench. In a computer, this could also be a crash.
! anna
And just now, the customer says yes. That is not lost. Temporal writes it in the book.
> customer temporal : yes, please repair it
= temporal : yes: written down : ok

# Somebody Else Carries On
The next morning, Ben comes to work. He has never seen this violin. He gets the book, and reads what is done.
* ben
> temporal ben : what is done so far
So he does not take it apart again. He starts with the next step: the glue.
> temporal ben : glue it
> ben temporal : done : ok
= temporal : nothing done twice : ok

# Thirty Days of Patience
Now the glue has to dry, for thirty days. Nobody stands there and waits. In the program, it is one single line: sleep for thirty days.
= temporal : wake me in 30 days : amber
You can switch off every computer in the workshop. After thirty days, Temporal knows what to do.
> temporal customer : it sings again! : ok

# The Glue Shop Is Closed
Next comes a cello. But there is no glue. The step fails.
* glue
! glue
x glue ben : no glue
Temporal tries again, after one hour, after two hours, after four. Nobody has to think of it.
x glue ben : no glue
x glue ben : no glue
^ glue
> glue ben : glue! : ok
> ben temporal : done : ok

# Nobody Answers
And then there is a viola. The strings are ordered, but the customer never answers.
> temporal ben : order the strings
> ben temporal : done
> temporal customer : do you agree?
= customer : ... : amber
After two weeks, the workshop stops waiting. It cancels the strings, and sends the viola back.
> temporal ben : cancel the strings : amber
> temporal customer : sent back

# What to Remember ~
Temporal keeps the book for long jobs. The people, or the programs, may come and go. The job carries on.
> temporal anna : next step : ok
+ temporal ben : next step : ok
But it is one more server to look after. For a small job, that is over in a second, you do not need it.
= temporal : for jobs that must not be lost : ok
