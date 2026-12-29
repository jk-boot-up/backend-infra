title NATS
sub A farm with sensors, pumps, and a farmer who is often out of reach.
node north 0 0 🌾 North field
node south 0 2 🌻 South field
node nats 1 1 📣 NATS
node farmer 2 0 👨‍🌾 Farmer
node pump 2 1 💧 Pump
node help 2 2 🐔 Helpers

# A Busy Farm ~
A farm has sensors in every field, pumps that can be asked a question, and a farmer who is often out of reach.
* north south pump farmer
NATS is a very small, very fast messenger. Programs talk about a subject, and whoever is interested listens.
> north nats : north.temperature
> nats farmer : north.temperature : ok
Some messages only matter now. Others must be waiting, when the farmer comes back.
= farmer : now, or later?

# Listening to the Fields
Each message has a subject, like north dot temperature. A listener may leave a part open.
> north nats : north.temperature 21
> south nats : south.temperature 24
> north nats : north.rain 3
One wants every temperature: twenty one, and twenty four. Another wants everything from the north: twenty one, and three.
> nats farmer : temperatures: 21, 24 : ok
> nats help : the north: 21, 3 : ok

# Asking a Pump
NATS can also carry a question. How full is the tank?
> farmer nats : how full is the tank?
> nats pump : how full?
The pump answers: sixty percent. The farmer never needed to know where the pump is.
> pump nats : 60 percent
> nats farmer : 60 percent : ok

# Three Helpers, One Bell
Three helpers wait for the bell. It rings thirty times. If all three ran each time, that would be a waste.
= help : three of them
So they form a group. Each ring goes to only one of them. Thirty rings, thirty answers.
> farmer nats : ring! 30 times
> nats help : one helper each time : ok
= help : 30 answers together : ok

# Nobody Was Listening
Somebody says: feed the chickens. But the barn is empty.
! help
> farmer nats : feed the chickens
x nats help : feed the chickens
A moment later, a helper walks in, and hears nothing. Plain NATS keeps nothing. If nobody listens, the message is gone.
^ help
= help : silence : bad

# The Diary
For things that must not be lost, NATS has a diary. It is called JetStream. Three notes are written, while the farmer is away.
> north nats : fox seen
> north nats : fence broken
> south nats : eggs collected
= nats : diary: 3 notes : ok
The farmer comes back, and reads all of them.
> nats farmer : fox, fence, eggs : ok

# Handling Each Job Once
A worker takes the three jobs. He confirms the first and the third. In the middle, he was interrupted.
> nats help : 3 jobs
> help nats : first: done : ok
> help nats : third: done : ok
So the one without a confirmation comes again: the broken fence. After that, nothing is left.
> nats help : fence broken, again : amber
> help nats : done : ok
= nats : jobs left: 0 : ok

# The Gate's Last State
Is the north gate open? Nobody wants to read the whole diary for that.
> farmer nats : north gate?
NATS can remember just the last value for each name. The gate is open.
> nats farmer : open : ok
And if you ask, it also knows what came before: open, closed, open.
= nats : open, closed, open

# What to Remember ~
There are two promises to choose from. Plain NATS is quick, and keeps nothing.
> north nats : temperature, now
> nats farmer : temperature : ok
JetStream writes things down, and delivers at least once. So ask yourself: does this message still matter tomorrow?
= nats : tomorrow? use the diary : ok
