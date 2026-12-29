title ActiveMQ Artemis
sub A cinema whose helpers are not always awake.
node shop 0 1 🎬 Ticket shop
node artemis 1 1 📮 Artemis
node printer 2 0 🖨️ Printer
node snack 2 1 🍿 Snack bar
node news 2 2 📰 Newsletter
node door 1 2 🚪 Cinema door

# A Cinema Goes Online ~
A cinema sells tickets online. The printer, the snack bar and the newsletter all need to hear about it.
* shop printer snack news
But they are not always switched on. A call to somebody who is asleep is lost.
! printer
x shop printer : ticket F7
So the shop gives its messages to Artemis. It keeps them, until somebody is ready.
^ printer
> shop artemis : ticket : ok

# A Ticket for the Printer
The printer is still switched off. The shop sends the ticket anyway, and goes on with its work.
! printer
> shop artemis : ticket F7
= artemis : 1 waiting : amber
Later, the printer is switched on, and the ticket for seat F seven comes out.
^ printer
> artemis printer : ticket F7 : ok
= printer : F7 printed : ok

# The Printer Jams
Next ticket: F eight. The paper jams. The printer hands the message back.
> artemis printer : ticket F8
= printer : paper jam! : bad
> printer artemis : F8, back : amber
Artemis sends it again, with a small mark: you may have seen this before. This time it works, and nothing is waiting.
> artemis printer : F8, sent before : ok
= printer : F8 printed : ok
= artemis : 0 waiting : ok

# Only What Matters to Me
Three seats are sold. But only one guest also wants popcorn.
> shop artemis : 3 seats
The snack bar has told Artemis what it cares about. So it only hears about seat A two.
> artemis snack : seat A2 : ok
= snack : nothing else : ok

# The Newsletter Was Asleep
The newsletter is switched off, while two seats are sold.
! news
> shop artemis : seat B1
> shop artemis : seat B2
But it is a subscriber with a name, and Artemis keeps its messages. It wakes up, and still hears both.
^ news
> artemis news : B1 : ok
> artemis news : B2 : ok

# Not Now, Later
Ten minutes before the film, there should be an announcement. But the shop wants to send it now, and forget about it.
> shop artemis : film starts : amber
Artemis holds the message. Right now, all is silent. A little later, it is heard.
= artemis : not yet... : amber
> artemis news : ten minutes to go! : ok

# VIPs First
A guest arrives, then another guest, and then the star of the film.
> shop artemis : guest
> shop artemis : another guest
> shop artemis : the star : ok
Messages can have a priority. The guests have four, and the star has nine. Artemis puts the highest one in front.
= artemis : star: 9, guests: 4 : ok
So when the door opens, the star goes in first. The guests follow, in the order they came.
> artemis door : the star : ok
> artemis door : guest
> artemis door : another guest
This only sorts messages that are still waiting. What was already handed over stays where it is.

# What to Remember ~
Artemis keeps messages until somebody has dealt with them. And it can hold, sort, and filter them.
> shop artemis : message
> artemis printer : when ready : ok
It speaks the standard language of Java for messages, called Jakarta Messaging. So your code can move to another broker with little change.
= artemis : a standard language : ok
