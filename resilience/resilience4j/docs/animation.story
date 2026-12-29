title Resilience4j
sub A radio station that must never go silent.
node show 0 1 🎙️ Radio show
node board 1 1 ☎️ Switchboard
node office 2 1 🌦️ Weather office
node news 2 2 📰 Newsroom
node note 1 2 🗒️ Last forecast

# Nobody Answers
Before every bulletin, a radio station phones the weather office. This morning, there is one short hiccup, and nobody answers.
> show office : the weather?
! office
The presenter has nothing to say. There is silence on the radio.
= show : ... silence : bad
One tiny problem somewhere else, and our own show is broken.

# Call Again
Most hiccups are short. So call again, but not for ever. Here, three times at most.
x show office : call
x show office : call again
^ office
> show office : call again
> office show : sunny : ok
= show : sunny : ok

# Wait Longer Each Time
But calling again at once, again and again, does not help an office that is in trouble. So wait a little longer each time.
> show office : after 1 second
> show office : after 2 seconds
> show office : after 4 seconds
= show : 1, 2, 4, 8, 16 seconds : ok
And if fifty stations do this in the same rhythm, they all call in the same moment. So each one adds a little bit of chance.
= office : not all at once : ok

# Hang Up in Time
Sometimes it is worse than no answer. Somebody picks up, and then says nothing, for a whole minute.
> show office : the weather?
= office : hmm... : amber
A slow answer can hurt more than no answer, because everybody is waiting. So the station sets a time limit, and hangs up.
= show : we hang up : ok

# Stop Calling
Today, the office is really closed. Calling every time is useless, and it costs time.
! office
* board
x show office : call
x show office : call
So there is a switchboard that counts. After four calls, at least half have failed. Now it refuses at once, without even trying.
> show board : call?
> board show : no, not now : amber
= board : open: 4 calls, 16 saved : ok
This is called a circuit breaker, like the one in your fuse box. When it is open, nothing goes through.

# One Careful Call
After a pause, the switchboard lets one call through, just to see.
= board : half open : amber
> show board : call
> board office : one call
> office show : sunny : ok
It works, and the second one too. So the switchboard goes back to normal.
> board office : one more
> office show : sunny : ok
= board : closed: all is well : ok

# Not All Lines at Once
The station has five telephone lines. If the weather office is slow, all five could end up waiting there.
= board : 5 lines
So the weather gets two lines, and no more. A third weather call is refused.
> board office : line 1
> board office : line 2
> board show : weather lines are busy : amber
The newsroom can still make its calls. In a ship, such walls are called bulkheads: one leak does not sink everything.
* news
> board news : 3 lines free : ok

# Say Something Useful
And if nothing helps? Then do not be silent. The station still has the last forecast.
! office
* note
x show office : call
> note show : sunny, an hour ago : ok
The presenter says: sunny, as we heard an hour ago. That is not perfect, but it is honest, and it is useful.
= show : on air : ok

# What to Remember ~
Other services will fail. The question is only what you do then.
! office
Try again, but not for ever. Do not wait too long. Stop when it is useless. Keep some lines free. And always have something to say.
> show board : careful
> note show : something useful : ok
