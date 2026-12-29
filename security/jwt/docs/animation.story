title JWT
sub A funfair, many rides, and a pass that every ride can check by itself.
node mia 0 1 👧 Mia
node booth 1 0 🎟️ Ticket booth
node carousel 2 0 🎠 Carousel
node ghost 2 2 👻 Ghost train, from 12
node friend 0 2 🧑 A friend

# Ask the Booth Every Time
At a funfair, some rides are only for older children. So before every ride, the man at the ride phones the ticket booth. How old is Mia?
> mia ghost : one ride, please
> ghost booth : how old is Mia?
> booth ghost : 9 years
> carousel booth : how old is Mia?
A hundred rides, a hundred phone calls. And if the booth does not answer, all rides stand still.
= booth : 100 calls : bad

# A Pass That Speaks for Itself
So the booth has a better idea. It checks the age once, and hands out a pass. On it stands the name, the age, and until when it is valid. And below that is a stamp.
> booth mia : name, age, end, stamp : ok
Now every ride can look at the pass by itself.
> mia carousel : my pass
> carousel mia : have fun : ok
> mia ghost : my pass
> ghost mia : too young : amber
And nobody phones the booth any more.
= booth : 0 calls : ok

# Everybody Can Read It
The pass looks like a secret code. But it is not. It is only written in other letters, and anybody can turn it back, without any key.
> mia friend : my pass
= friend : Mia, 9 years old : amber
So never write something on it that nobody should know. The stamp protects it against changes, and not against reading.

# Mia Makes Herself Older
Mia really wants to go on the ghost train. So she changes the nine into a twelve.
= mia : 12 years old! : amber
> mia ghost : my new pass
> ghost mia : stamp does not fit : bad
The stamp was made for a nine. For a twelve, it would look different. And only the booth can make it.
Then she tries a trick, and writes on the pass: this pass needs no stamp.
> mia ghost : I need no stamp : amber
> ghost mia : I decide that : bad
The ride decides which stamps it accepts. It must never ask the pass. Real programs have fallen for this.

# Who Owns the Stamp
How does a ride know the right stamp? If all of them share one secret, then every ride can check. But then, every ride can also make passes.
> carousel friend : a pass, 99 years old : bad
> friend ghost : my pass
> ghost friend : have fun : bad
So we use two keys that belong together. A private one, that makes stamps, and stays in the booth. And a public one, that can only check. Every ride gets that one.
> booth carousel : key for checking : ok
+ booth ghost : key for checking : ok
= booth : key for stamping : ok

# The Pass Runs Out
Every pass has an end. After fifty nine minutes, it is still good. After sixty, it is not.
> mia carousel : after 59 minutes
> carousel mia : have fun : ok
> mia carousel : after 60 minutes
> carousel mia : it has run out : amber
That is important, because of what happens next.

# A Lost Pass
Mia loses her pass, and somebody finds it. For the ride, it is a perfectly good pass. It has a stamp, and it is still valid.
> mia friend : lost : bad
> friend carousel : a good pass
> carousel friend : have fun : bad
Nobody asks the booth any more. That was the whole idea. So nobody knows that it was lost. The rides need a list of passes that do not count.
> booth carousel : do not accept this : amber
> friend carousel : a good pass
> carousel friend : it is on the list : ok
The shorter a pass is valid, the shorter this list. So short passes are good passes.

# What to Remember ~
A pass that carries its own facts saves a lot of questions.
> booth mia : a stamped pass : ok
> mia carousel : no phone call : ok
But it can be read by everybody, and it is hard to take back. So write little on it, and let it end soon.
= mia : short and small : ok
