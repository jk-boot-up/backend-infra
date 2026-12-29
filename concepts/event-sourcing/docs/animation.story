title Event Sourcing and CQRS
sub A village chess club that writes down every game, and not only the points.
node player 0 1 ♟️ Players
node desk 1 1 🧑‍💼 Club desk
node book 1 2 📓 Notebook
node points 2 0 🏆 Points board
node rivals 2 2 ⚔️ Who beat whom
node photo 1 0 📷 Photo

# Only the Result
A chess club has a slate on the wall, with the points of every player. After a game, the number is wiped off, and a new one is written.
> player points : Ida won
= points : Ida 2, Max 1, Zoe 1
One day somebody asks: why does Ida have two points? Against whom did she win? The slate does not know. It has forgotten everything except the result.
= points : why? No idea : bad

# Write Down What Happened
So the club begins a notebook. It does not contain points. It contains what happened: Ida beat Max. Max beat Zoe.
> player desk : Ida beat Max
> desk book : Ida beat Max : ok
> desk book : Max beat Zoe : ok
Before something is written down, the desk checks it. Bob is not a member, so this game does not count.
> player desk : Ida beat Bob
> desk player : not a member : bad
Lines are only ever added. Nothing is wiped out. Each line is called an event.
= book : 7 lines : ok

# Count It Again
And the points? They are simply counted from the notebook.
> book points : line by line
= points : Ida 2, Max 1, Zoe 1 : ok
If somebody wipes the board, it does not matter. Count again, and it is the same.
- points
> book points : once more
= points : Ida 2, Max 1, Zoe 1 : ok

# A New Question
Now somebody wants to know who has beaten whom. Nobody ever thought of that question. But the notebook has the answer, even for all the old games.
> book rivals : every old game
= rivals : Ida beat Max, once : ok
So there is one place for writing, and there are many boards for reading. Each board answers one question, and is good at it. This is called C Q R S.
> book points : for points
+ book rivals : for rivals

# The Board Is a Little Late
Max has just won. It is in the notebook. But the boy who updates the board is still on his way.
> player desk : Max won
> desk book : Max beat Ida : ok
= points : Max 1? : amber
A moment later, it is right. So your program has to live with boards that are sometimes a little behind.
> book points : one new line
= points : Max 2 : ok

# A Mistake Stays in the Book
Zoe's victory was a mistake. The pieces were set up wrong. Can we tear out the page? No. We add a new line, which says that the old one does not count.
> player desk : that was wrong
> desk book : a correction : amber
> book points : a correction
= points : Zoe 0 : ok
The wrong line is still there. So everybody can see what we believed, and when we knew better.
= book : both lines are there : ok

# A Photo Saves Time
Years later, the notebook has five thousand lines. To count them all again takes a while.
> book points : 5010 lines : amber
So every night, somebody takes a photo of the board. Next time, start with the photo, and read only the lines after it.
> points photo : last night's board
> photo points : start here : ok
> book points : 1 new line : ok
= points : the same result : ok
And if a photo gets lost, nothing is lost. The notebook knows everything.

# What to Remember ~
Keep what happened. The present can always be worked out from it.
> desk book : what happened : ok
> book points : the present : ok
But for a simple list of addresses, a normal table is just fine. A notebook is worth it when the way matters, and not only the result.
= book : when the way matters : amber
