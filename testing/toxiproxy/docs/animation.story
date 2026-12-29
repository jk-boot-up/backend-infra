title Toxiproxy
sub A station in the ice, an institute at home, and a line that is rarely good.
node station 0 1 🧊 Polar station
node line 1 1 📡 Line (Toxiproxy)
node home 2 1 🏛️ Institute at home
node notebook 0 2 📓 Notebook

# A Perfect Line
A station in the ice reports the temperature to an institute at home. Minus thirty one degrees.
> station line : -31
> line home : -31 : ok
> home line : thank you
> line station : thank you : ok
At the desk where this program was written, the line was always as good as that. In the ice, it is not. So we put something in between that can make the line bad on purpose.
= line : bad on purpose : amber

# A Slow Line
First, we make it slow. The answer needs three seconds.
> station line : -32
> line home : -32 : ok
= line : 3 seconds : amber
> line station : thank you : amber
It works, but for three seconds, the radio was busy, and could do nothing else. With a hundred reports, that is five minutes.
= station : busy, busy, busy : amber

# Nobody Hangs Up
Worse than slow is silent. No answer, and no error. Nobody hangs up. Without a limit, the station would listen for ever.
> station line : -33
= line : silence : bad
= station : hello? : bad
So the radio needs a rule. After one second, I give up. Every call over a network needs such a limit.
= station : I give up after 1 second : ok

# The Line Is Cut
Then a storm comes, and the line is dead. Three reports, and none gets through.
! line
x station line : report : bad
The careful station does not throw them away. It writes them into a notebook.
> station notebook : 3 reports : ok
When the line is back, it sends them, the oldest one first.
^ line
> notebook station : 3 reports
> station line : 3 reports : ok
> line home : 3 reports : ok
= notebook : empty : ok

# Heard, but No Thank You
Now the nasty one. The report arrives at home. But the thank you gets lost on the way back.
> station line : report 7
> line home : report 7 : ok
> home line : thank you
= line : cuts the answer : bad
The station hears nothing. Was the report lost, or only the answer? It cannot know. So it sends the report again.
= station : did they get it? : amber
> station line : report 7, again
> line home : report 7, again : bad
Now it is written down twice.
= home : report 7, twice : bad

# Look at the Number
So the institute looks at the number of the report. Seven? I have that already. It says thank you, and writes down nothing.
> station line : report 8
> line home : report 8 : ok
= line : cuts the answer : bad
> station line : report 8, again : amber
> line home : report 8, again
= home : report 8, once : ok
Now sending twice does no harm. And that is the only way to be safe on a bad line.

# What to Remember ~
On your own desk, the network is perfect. Make it bad, before the world does it for you.
= line : slow, silent, cut : amber
Give up in time. Keep what did not get through. And make sure that sending twice does no harm.
= station : I give up in time : ok
= notebook : nothing gets lost : ok
= home : nothing counts twice : ok
