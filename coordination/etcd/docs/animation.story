title etcd
sub Warehouse robots, and one notebook that nobody may lose.
node boss 0 1 🧑‍💼 The boss
node book 1 1 📓 etcd, the notebook
node ada 2 0 🤖 Ada
node bob 2 1 🤖 Bob
node cleo 2 2 🤖 Cleo

# A Warehouse Full of Robots ~
Robots carry boxes in a warehouse. They need to know what to do, and they must agree with each other.
* ada bob
So there is one shared notebook. In real life, several computers keep it together, so it survives when one breaks. It is called etcd.
> ada book : what is my task?
> bob book : what is my task?
Kubernetes, which runs programs for many companies, keeps its whole memory in etcd.
= book : small, but very important : ok

# Writing a Line
Each line has a name, like a path, and a value. The boss writes two tasks.
> boss book : ada/task = box 12
> boss book : bob/task = box 15
The robots read their own lines.
> book ada : box 12 : ok
+ book bob : box 15 : ok

# What Did It Say Before?
Now the boss changes Ada's task to box ninety nine.
> boss book : ada/task = box 99
= book : ada: box 99
What did it say before? etcd counts every change, so you can ask for an earlier moment: box twelve.
> boss book : and before that?
> book boss : box 12 : ok

# "Robots, Listen!"
A new listener joins late. It tells the notebook where it stopped reading.
> bob book : what did I miss?
First it hears what it missed: Ada has box ninety nine.
> book bob : ada: box 99 : amber
And then, what happens right now: Bob, come home. Nothing is lost in between. This is called a watch.
> boss book : bob: come home
> book bob : bob: come home : ok

# An Empty Battery
Robot Cleo signs in, but only for two seconds. She has to keep renewing it.
* cleo
> cleo book : I am here, 2 seconds : ok
> cleo book : still here : ok
Then her battery is empty. She cannot even say goodbye.
! cleo
But nobody renews the line, so it disappears. Robots awake now: zero. This is called a lease.
= book : robots awake: 0 : amber

# Two Robots, One Box
Ada and Bob both want box seven. The rule is: write your name, only if there is no name yet.
> ada book : box 7, if it is free
= ada : it is yours : ok
Bob is a moment later. The notebook checks and writes in one step, so there can be no mistake.
x bob book : box 7, if it is free
= bob : too late, ada has it : bad

# What to Remember ~
etcd is a small notebook for settings, and for agreements between programs. Every line has a history, and everyone hears about changes.
> boss book : a change
> book ada : a change : ok
+ book bob : a change : ok
It is not for your business data. And old history is thrown away regularly, so it is not an archive.
= book : small facts only : amber
