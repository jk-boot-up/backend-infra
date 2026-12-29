title Consul
sub A food court, and a board that only shows kitchens that are really cooking.
node waiter 0 1 🧑‍🍳 Waiters
node board 1 1 📋 Consul, the board
node napoli 2 0 🍕 Napoli
node roma 2 1 🍕 Roma
node chef 2 2 👩‍🍳 Chef

# A Busy Food Court ~
A food court has many kitchens. They open, close, and move, all the time.
* waiter napoli roma
The waiters should not have to remember which kitchen is where. An old list sends them to a closed door.
x waiter roma : one pizza
So they ask the board. For programs, that board is Consul: a phone book that is always up to date.
> waiter board : who makes pizza?

# Putting a Name on the Board
When a kitchen opens, it writes its own name on the board, and what it cooks.
> napoli board : Napoli: pizza : ok
> roma board : Roma: pizza : ok
Nobody else has to do it. This is called registering a service.
= board : pizza: Napoli, Roma : ok

# "Who Makes Pizza?"
A waiter asks the board: who makes pizza?
> waiter board : pizza?
The answer: Napoli and Roma. He can choose one, and go straight there.
> board waiter : Napoli, Roma : ok
> waiter napoli : one pizza : ok

# The Oven Breaks
The board does not just believe the kitchens. Again and again, it checks: are you well?
> board napoli : are you well?
+ board roma : are you well?
Then Roma's oven breaks.
! roma
A moment later, Roma is not on the list any more. Nobody is sent to a kitchen that cannot cook.
= board : pizza: Napoli : amber
> board waiter : Napoli : ok

# Tell Me When It Changes
A waiter could ask every second: is Roma back? That is tiring, for both of them.
> waiter board : and now?
> waiter board : and now?
Instead, he asks one time, and waits. The board only answers when something changes.
> waiter board : tell me when it changes
= waiter : waiting
Roma cooks again, and the waiter knows it at once.
^ roma
> board waiter : Napoli, Roma : ok

# The Dish of the Day
The board can also keep small notes. The dish of the day is soup.
= board : dish of the day: soup
The chef and the owner have both read it. The chef changes it to salad.
> chef board : salad : ok
= board : salad : ok
The owner still thinks it is soup, and wants to write pasta. The board refuses, because the note has changed since. So nobody overwrites news they have not seen.
x waiter board : owner: pasta

# One Key for the Cellar
There is only one key for the cellar. The cook takes it.
> chef board : cellar key, please
> board chef : key : ok
The cleaner wants it too, but has to wait.
x waiter board : cleaner: the key?
The cook brings it back, and now the cleaner gets it. In programs, this is a lock.
> chef board : key is back
> board waiter : key : ok

# What to Remember ~
Consul is a phone book for programs. It knows where each one is, and leaves out those that are not well.
> napoli board : I am here
> board waiter : healthy ones only : ok
It is only as good as its checks, so test what a kitchen really needs. And remember the last answer for a while, in case the board itself is away.
= waiter : remembers the last answer : ok
