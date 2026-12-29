title Nginx
sub A village bakery becomes famous overnight.
node guests 0 0 🧑‍🤝‍🧑 Visitors
node robot 0 2 🤖 Voting robot
node nginx 1 1 🚪 Nginx, front door
node first 2 0 💻 First computer
node second 2 2 💻 Second computer

# Famous Overnight ~
A village bakery has a small website, on one computer. Then a newspaper writes about its bread.
* first
> guests first : a few visitors
Now thousands of people come, and one computer is not enough.
> guests first : thousands! : bad
= first : too much : bad
So the bakery puts Nginx at the front door, and a second computer behind it. Visitors still see only one address.
> guests nginx : one address : ok
* second

# The Front Page
Most visitors only want the front page. It is always the same, for everybody.
> guests nginx : front page
Nginx has that page itself, and hands it out. The computers behind it do not even notice.
> nginx guests : Welcome to the bakery : ok
= first : 0 requests : ok
= second : 0 requests : ok

# Two Computers, One Address
Other questions need a real program. Nginx passes them on, in turn, to one computer, and then to the other.
> guests nginx : 10 questions
> nginx first : 5
+ nginx second : 5
Ten questions, five for each. The visitors see no difference.
= first : 5 : ok
= second : 5 : ok

# One Computer Stops
Then the first computer breaks.
! first
A request is already on its way there. Nginx sees that it failed, and quietly asks the other one.
x nginx first : question
> nginx second : question : ok
Ten requests, ten good answers, all from the second computer. Not a single visitor saw an error.
> nginx guests : 10 answers : ok
= second : did all 10 : ok

# The Same Menu, a Thousand Times
A thousand people ask for today's menu. The program would make the same page a thousand times.
> guests nginx : menu?
The first time, Nginx has no copy. That is a miss. It asks the program, and keeps the answer.
> nginx second : menu?
> second nginx : menu : ok
= nginx : a copy of the menu : ok
The next nine hundred and ninety nine get the copy. The program worked only once.
> nginx guests : 999 copies : ok
= second : asked once : ok

# The Robot That Votes
The bakery asks: which is the best bread? And somebody builds a robot, that votes again and again.
> robot nginx : 50 votes! : bad
Nginx counts how quickly each visitor asks. Three votes get through. Forty seven are sent away.
> nginx second : 3 votes
> nginx robot : 47 sent away : bad

# Who Is Really Asking?
There is one last problem. The program behind the door now thinks that every visitor is Nginx.
> nginx second : from Nginx? : amber
So Nginx adds a small note, with the visitor's real address.
> guests nginx : hello
> nginx second : visitor's address : ok

# What to Remember ~
Nginx is the front door of a website. Simple pages it hands out itself. The rest it passes on.
> guests nginx : page?
> nginx guests : here : ok
Asking a second computer is only safe, when doing something twice does no harm. So Nginx does not repeat an order by itself, and that is good.
> nginx second : a question: safe to repeat : ok
> nginx first : an order: only once : amber
