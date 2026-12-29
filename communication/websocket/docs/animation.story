title WebSocket
sub An old clock is for sale, and people at home want to hear every bid.
node ada 0 0 👩 Ada
node ben 0 1 👨 Ben
node cleo 0 2 👵 Cleo
node house 1 1 🔨 Auction house
node bids 2 1 📋 List of bids

# Anything New
An auction house sells an old clock. Ada sits at home, and wants to follow it. So her computer asks, every second: anything new?
> ada house : anything new?
> house ada : no
> ada house : anything new?
> house ada : no
After one minute, that is sixty questions. And only three times, something had happened.
= ada : 60 questions, 3 answers : bad
This is how the normal web works. You ask, and you get an answer. The server can never speak first.

# The Line Stays Open
So Ada calls once, and nobody hangs up. This open line is a web socket.
> ada house : hello, I am Ada
> house ada : welcome Ada : ok
Ben and Cleo call too. Three lines are open now, and it costs almost nothing while nobody speaks.
> ben house : hello
+ cleo house : hello
= house : 3 open lines : ok

# Everybody Hears It
Ada offers one hundred. The auction house tells everybody, in the same moment. Nobody had to ask.
> ada house : bid 100
> house bids : 1: Ada, 100
> house ada : Ada offers 100 : ok
+ house ben : Ada offers 100 : ok
+ house cleo : Ada offers 100 : ok

# Only for One
Ben offers ninety. That is too low. Only he needs to know that.
> ben house : bid 90
> house ben : too low : amber
So he offers one hundred and twenty. And this, again, is for everybody.
> ben house : bid 120
> house bids : 2: Ben, 120
> house ada : Ben offers 120 : ok
+ house ben : Ben offers 120 : ok
+ house cleo : Ben offers 120 : ok

# Are You Still There
Sometimes it is quiet for a long time. Is the line still open, or is it dead? You cannot hear the difference.
= house : so quiet... : amber
So one side gives a tiny knock, and the other one knocks back. This is called ping and pong.
> cleo house : ping
> house cleo : pong : ok

# The Line Breaks
At Cleo's house, the internet fails for a moment, and the line breaks. The others are told that she has left.
! cleo
> house ada : Cleo has left
+ house ben : Cleo has left
Meanwhile, the auction goes on. There are two more bids, and Cleo does not hear them.
> ada house : bid 150
> house bids : 3: Ada, 150
> ben house : bid 180
> house bids : 4: Ben, 180
x house cleo : 180 : bad

# What Did I Miss
Cleo's internet is back, and she calls again. She remembers the number of the last bid that she heard.
^ cleo
> cleo house : I know up to bid 2
The auction house keeps a list. So it can tell her exactly what she missed.
> bids house : 3 and 4
> house cleo : 3: Ada, 150 : ok
> house cleo : 4: Ben, 180 : ok
The line itself remembers nothing. You have to build that yourself.

# What to Remember ~
A web socket is a line that stays open, and both sides may speak at any time. It is good for chats, games, live scores, and auctions.
> ada house : a bid
> house ben : at once : ok
+ house cleo : at once : ok
But lines break. So give every message a number, and be ready to catch up.
> bids cleo : what you missed : ok
