title Consistent Hashing
sub Food trucks round a lake, and guests who do not like to change.
node guests 0 1 🧑‍🤝‍🧑 Guests
node path 1 1 🏞️ Path round the lake
node noodles 2 0 🍜 Noodles
node tacos 2 1 🌮 Tacos and Waffles
node soup 2 2 🥣 Soup
node curry 1 2 🍛 Curry

# Counting Off
Four food trucks stand at a lake. Each guest always goes to the same truck, because it already knows what they like. The guests count off: one, two, three, four.
> guests noodles : 2508
+ guests tacos : 2528 and 2441
+ guests soup : 2523
Then the soup truck leaves. Now everybody counts to three instead of four.
! soup
And nearly everything changes. Seven and a half thousand of ten thousand guests end up at another truck. Only a quarter really had to.
> guests noodles : who are you? : bad
+ guests tacos : who are you? : bad
= guests : 7535 changed truck : bad

# A Path Round the Lake
So they use the path round the lake. Each truck stands somewhere on it.
* path
> noodles path : I stand here
+ tacos path : we stand here
+ soup path : I stand here
Each guest gets a starting place on the same path, made from their name. From there they walk on, until they reach the first truck.
> guests path : start at step 346
> path tacos : first truck: Tacos : ok
In a computer, the guests are keys, the trucks are servers, and the path is called a hash ring.

# Unequal Shares
But chance is not fair. If two trucks stand close together, one of them gets hardly anybody.
> guests path : walk on
> path noodles : 7661 guests : bad
+ path soup : 600 guests : bad
= tacos : Waffles: only 29 : bad

# Many Flags
So each truck puts up two hundred flags, all round the lake. The next flag tells you where to go.
> noodles path : 200 flags
+ tacos path : 200 flags each
+ soup path : 200 flags
Now each truck gets about a quarter. These flags are called virtual nodes.
> path noodles : 2726 : ok
+ path tacos : 2382 and 2494 : ok
+ path soup : 2398 : ok

# A Truck Leaves
Soup leaves again, and takes its flags down. Its guests simply walk on to the next flag.
! soup
> guests path : 2398 guests walk on
> path noodles : some of them : ok
+ path tacos : some of them : ok
Everybody else stays where they were. Two thousand four hundred guests change, and not seven and a half thousand.
= guests : all others stay : ok

# A New Truck
A curry truck arrives, and puts up its own flags.
* curry
> curry path : 200 flags
It takes a few guests from each of the others. And whoever changes, goes to the new truck. Nobody swaps between the old ones.
> path curry : 2432 guests : ok
= noodles : a few less
= tacos : a few less

# A Bigger Truck
The noodle truck now has two cooks. So it puts up twice as many flags.
> noodles path : 400 flags
It gets about twice as many guests. That is how strong and weak servers can work side by side.
> path noodles : 5535 : ok
+ path tacos : 2139 and 2326 : ok

# What to Remember ~
With consistent hashing, a server can come or go, and only its own share of the keys moves.
> guests path : a key
> path noodles : its server : ok
But it spreads the keys, not the work. If everybody wants the same dish, one truck still has a long line.
= noodles : one very popular dish : amber
