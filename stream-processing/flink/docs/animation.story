title Flink
sub A bank that wants to stop card thieves while they are still shopping.
node cards 0 1 💳 Card payments
node flink 1 1 🐿️ Flink
node memory 1 2.3 🧠 Its memory
node bank 2 0 🏦 The bank
node aside 2 2 📥 Put aside

# Catch the Thief ~
Thieves often test a stolen card with a tiny payment. Then they try a big one, right away.
> cards bank : 1
> cards bank : 900 : bad
A list that is checked tomorrow does not help. The money is gone.
= bank : too late : bad
Flink watches events that never stop. It remembers what it needs about each card, and speaks up at once.
> cards flink : payments
> flink memory : remember
> flink bank : stop! : ok

# A Tiny Payment, Then a Big One
Card A pays one. Flink makes a note.
> cards flink : card A: 1
> flink memory : A: tiny payment : amber
Twenty seconds later, the same card pays nine hundred. Stop!
> cards flink : card A: 900
> flink bank : stop card A : bad
Card B pays forty, and then nine hundred. That is allowed. Flink keeps the notes for each card apart.
> cards flink : card B: 40, then 900
= flink : B is fine : ok

# Forgetting After a Minute
Card C also pays one. Flink makes a note, and sets a clock for one minute.
> cards flink : card C: 1
> flink memory : C: tiny, for 1 minute : amber
Nothing happens, and the note is thrown away. When nine hundred comes five minutes later, it is just a normal payment.
= memory : note thrown away : ok
> cards flink : card C: 900
= flink : no warning : ok

# Payments for Each Hour
The bank wants a sum for every hour. But one payment, made just before nine, arrives a little after nine.
> cards flink : made at 8, arrives at 9 : amber
Flink looks at when it was made, and not when it arrived. So it still counts for eight o'clock.
= flink : counts for 8 o'clock : ok
> flink bank : 8 o'clock: 60 : ok
> flink bank : 9 o'clock: 12 : ok

# A Payment That Comes Far Too Late
But how long should it wait? Here is one from eight o'clock, and it is already half past nine.
> cards flink : card F: 99, very late : amber
The sum for eight has long been sent. So this payment is put aside, where a person can look at it. It is not simply lost.
> flink aside : card F: 99 : amber

# The Computer Breaks
Two thousand payments arrive, of one each. After twelve hundred, the computer breaks.
> cards flink : 1200 payments
! flink
From time to time, Flink has saved its memory, and its place in the stream. That is called a checkpoint.
= memory : last checkpoint : ok
It goes back there, and carries on. The total is exactly two thousand. Nothing lost, and nothing counted twice.
^ flink
> memory flink : carry on from here : ok
> flink bank : total: 2000 : ok

# What to Remember ~
Flink remembers something about every card, works with the time of the event, and survives a crash.
> cards flink : event
> flink memory : remember : ok
> flink bank : answer : ok
You must choose how long to wait for late events. A longer wait gives a better answer, but a later one.
= flink : how long do you wait? : amber
