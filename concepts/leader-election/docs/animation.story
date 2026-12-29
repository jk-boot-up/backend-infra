title Leader Election
sub Five climbers in a storm, and only one of them may lead.
node ali 0 0 🧗 Ali
node bea 0 2 🧗‍♀️ Bea
node cem 1 1 🧗‍♂️ Cem
node dora 2 0 🧗‍♀️ Dora
node emil 2 2 🧗 Emil

# No Guide Yet
Five climbers are on a mountain. Somebody has to lead. Bea raises her hand, and asks the others for their votes.
> bea ali : may I lead?
+ bea cem : may I lead?
+ bea dora : may I lead?
+ bea emil : may I lead?
Everybody has one vote. And the rule is: you need more than half of the whole team. Three of five.
> ali bea : yes : ok
+ cem bea : yes : ok
+ dora bea : yes : ok
= bea : the guide : ok

# The Guide Is Silent
Every few seconds, Bea calls: follow me! But then her radio breaks, and nobody hears her any more.
! bea
= ali : no call? : amber
= cem : no call? : amber
Everybody waits for a while. Dora is the first who has waited long enough. A new round begins, and she asks for votes.
> dora ali : round 2, may I lead?
+ dora cem : round 2, may I lead?
> ali dora : yes : ok
+ cem dora : yes : ok
= dora : the guide : ok

# Two Hands at Once
What if two raise their hands in the same moment? Ali gets one more vote, and so does Cem. Emil is asleep.
= emil : asleep : amber
> bea ali : yes
+ dora cem : yes
= ali : 2 votes : amber
= cem : 2 votes : amber
Two against two. Nobody has three, so nobody leads. If both ask again at once, it happens again.
So each of them waits for a time that a dice decides. Cem is a little faster, asks again, and wins.
= ali : waits 9 seconds
= cem : waits 8 seconds
> cem bea : may I lead?
+ cem dora : may I lead?
= cem : the guide : ok

# The Bridge Breaks
Then a bridge breaks. Ali, the guide, is on one side with Bea. The other three cannot hear them any more.
= ali : the old guide
x ali cem : follow me! : bad
The three elect Cem. Three of five, that is enough.
> dora cem : yes : ok
+ emil cem : yes : ok
= cem : the guide : ok
On the other side, Bea tries it too. But there are only two of them. Two is not more than half of five.
> ali bea : yes
= bea : only 2 votes : bad
And that is the point. There can never be a majority on both sides.

# The Old Guide Comes Back
The bridge is repaired. Ali never heard of the election, and still thinks that he leads.
= ali : I am the guide : amber
= cem : I am the guide : ok
> ali cem : follow me, says round 1 : amber
But the others already know round two. The higher number wins, and Ali steps down at once.
> cem ali : we are in round 2 : ok
= ali : I follow Cem : ok

# Why Five and Not Four
How many climbers should there be? With three, one may be missing. With five, two may be missing.
= ali : 3 climbers: 1 may be missing : ok
= dora : 5 climbers: 2 may be missing : ok
But with four, you need three votes, so still only one may be missing. The fourth does not help.
= bea : 4 climbers: still only 1 : amber
That is why such groups almost always have three or five members.

# What to Remember ~
More than half of all votes. Then there can be only one.
> ali cem : yes
+ bea cem : yes
= cem : the guide : ok
A new round for every election, and the higher round wins.
> cem dora : round 3 : ok
+ cem emil : round 3 : ok
