title gRPC
sub A ski resort, where lifts and control room speak one short, strict language.
node lift 0 1 🚡 Lift
node contract 1 0 📜 Contract
node room 2 1 🎛️ Control room
node mast 0 2 🌬️ Wind mast
node old 0 0 🕰️ Old program

# One Contract ~
In a ski resort, the lifts and the control room talk all day long. They must never misunderstand each other.
> lift room : ???
So first, they write a contract. It says exactly what you can ask, and what the answer looks like.
* contract
Then both sides are built from this one file, even in different programming languages. That is gRPC.
> contract lift : built from it : ok
+ contract room : built from it : ok

# A Question, an Answer
The simplest call: how many people are waiting at Sun Peak?
> lift room : Sun Peak?
> room lift : running, 12 waiting : ok
In the program, this looks like calling a normal method. But the answer comes from another computer.

# Short Words
Other systems send readable text. The word waiting is written out every time.
> room lift : as text: 54 bytes : amber
With a contract, both sides already know the words. So only a small number is sent for each. The same answer is much smaller.
> room lift : 14 bytes : ok
With millions of messages, that makes a big difference.

# Tell Me When It Changes
Asking again and again is boring. So the lift asks only once: tell me when it changes. The line stays open.
> lift room : tell me about Sun Peak
> room lift : 12 waiting
> room lift : 30 waiting : amber
> room lift : 4 waiting : ok
One question, and many answers.

# Many Readings, One Summary
It also works the other way round. A wind mast sends a thousand readings, one after the other.
* mast
> mast room : 20 km/h
> mast room : 21 km/h
> mast room : ...1000 readings
And at the end, there is one single answer: the strongest wind was sixty six.
> room mast : strongest: 66 : ok

# Both Sides Talk
And sometimes both want to talk, whenever they like. Just like a radio.
> lift room : all well here
> room lift : understood : ok
> lift room : snow on the track : amber
> room lift : a snow plough is coming : ok

# Not for Ever
In Fog Valley, nobody ever picks up. So every call can have a time limit. After half a second, we stop waiting.
> lift room : Fog Valley?
= room : ... : bad
= lift : time is up : amber
And a lift that does not exist? The answer is a clear word: not found. So the program knows what to do next.
> lift room : Moon Lift?
> room lift : NOT_FOUND : amber

# An Old Program, a New Lift
Years later, there are lifts with heated seats. The contract gets a new line, with a new number. The old numbers stay as they are.
> contract lift : new: heated seats
An old program receives this message. It reads the three things it knows, and skips the rest.
* old
> lift old : 4 facts
= old : understands 3 : ok
And when an old lift says nothing about heating, the new program assumes: no. So you never have to replace everything on the same day.
> old room : 3 facts
= room : heated: no : ok

# What to Remember ~
One contract, and both sides are built from it. The messages are small, and lines can stay open in both directions.
> contract lift : the same : ok
+ contract room : the same : ok
It is made for your own services talking to each other. For the whole world outside, REST is easier.
= room : for your own services : amber
