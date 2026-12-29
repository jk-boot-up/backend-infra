title OpenTelemetry
sub A small clinic, and a law: no patient's name may leave the building.
node program 0 1 🩺 Clinic program
node coll 1 1 🧹 The Collector
node own 2 0 🖥️ Clinic's screen
node other 2 2 🤝 Helpers next door

# How Is the Program Doing? ~
A small clinic has a program for appointments. The people who run it want to see how it is doing.
> program own : how I am doing
But every screen wants the news in its own language. A new screen would mean changing the program again.
> program own : language 1
> program other : language 2 : amber
OpenTelemetry is one common language for all of that. You write it once, and choose later who listens.
> program coll : one language : ok
> coll own : news
+ coll other : news

# One Program, Three Kinds of News
Three patients come in. The program reports three kinds of things.
> program coll : steps: 6
The steps it took, with their times. The lines of its diary. And a counter, for the visits.
> program coll : diary lines: 3
> program coll : visits: 3 : ok
In books, you will find them as traces, logs, and metrics.
= coll : traces, logs, metrics : ok

# They Belong Together
The diary says: a visit in room two. What exactly happened there?
> program coll : a visit in room 2
Every line carries the number of its visit. So we find the steps that belong to it: visit, and look up the file.
= coll : same number: 2 steps : ok
> coll own : line and steps together : ok

# No Names Leave the Building
The program recorded the name of the patient, the phone number, and the room.
> program coll : name, phone, room : bad
The law says that no name may leave. So the Collector takes them out. Only the room goes on.
= coll : name and phone removed : ok
> coll own : room : ok
+ coll other : room : ok
Ida, Jon and Kim do not appear anywhere.

# Nobody Cares About the Heartbeat
The program also says: I am alive. A hundred times.
> program coll : I am alive, 100 times : amber
That is noise, and storing it costs money. The Collector drops it. Received: zero.
x coll own : I am alive
= own : 0 heartbeats : ok

# Two Listeners
The clinic has its own screen. And the helpers next door want to see the news too.
> program coll : 6 steps
> coll own : 6 steps : ok
+ coll other : 6 steps : ok
The program does not know about any of them. It only knows one address: the Collector. So next year, they can change the screen, without touching the program.
= program : knows 1 address : ok

# What to Remember ~
One language for everything a program can tell about itself. And one place, that cleans it and passes it on.
> program coll : everything
> coll own : what is allowed : ok
The best way to protect a name is not to record it at all. The Collector is only the second lock on the door.
= program : do not record names : ok
