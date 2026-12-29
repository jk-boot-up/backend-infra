title Transactions
sub A beekeeper's shop, two sellers, and one shelf of honey.
node rosa 0 0 👩‍🌾 Rosa
node tom 0 2 🧑‍🌾 Tom
node shelf 1 1 🍯 Honey shelf
node cash 2 0 💶 Cash box
node dogs 2 2 🐕 Dogs

# Both or Neither
A customer wants six jars of honey. Rosa puts the money into the cash box first, and then she goes to the shelf.
> rosa cash : 60 euros
> rosa shelf : 6 jars, please
But there are only five. So the shelf says no.
> shelf rosa : only 5 : bad
What about the money? It goes back too. Either both things happen, or neither of them. That is a transaction.
> cash rosa : 60 euros back : ok
= cash : 100, as before : ok
= shelf : 5, as before : ok

# Half-Done Work
Rosa takes all five jars into her hands, but the customer has not paid yet. How many are left?
> shelf rosa : 5 jars : amber
If Tom could see half-done work, he would say: the honey is sold out.
> shelf tom : 0 jars? : bad
Then the customer changes his mind, and it was never true. So normally, others see only work that is finished.
> rosa shelf : 5 jars back
> shelf tom : 5 jars : ok

# The Same Question, Two Answers
Tom counts the honey for his weekly list. Five. In between, Rosa sells two. Tom counts again, and now there are three. His list no longer adds up.
> shelf tom : 5 jars
> shelf rosa : 2 jars
> shelf tom : 3 jars? : bad
So Tom can ask for a frozen moment. For him, time stands still until his list is finished.
= tom : a frozen moment : ok
> shelf tom : still 5 : ok

# The Last One Writes Over It
Now both sell at the same time. Both read: five jars. Rosa sells two, and writes: three. Tom sells one, and writes: four.
> shelf rosa : 5
+ shelf tom : 5
> rosa shelf : now 3
> tom shelf : now 4 : bad
Four? Three jars are gone, so there should be two. Tom has written over Rosa's work.
= shelf : says 4, but has 2 : bad
So Tom adds a small condition. Write this, but only if nobody has been faster than me.
> tom shelf : only if unchanged : ok
> shelf tom : somebody was faster : amber
He reads again, and tries again. Now it is right.
> tom shelf : now 2 : ok
= shelf : 2, correct : ok

# One Dog Must Stay Awake
Two dogs guard the bees, and one of them must always stay awake. Bello looks: two are awake, so I can sleep. Luna looks at the same moment, and thinks the same.
> dogs rosa : Bello: 2 are awake
+ dogs tom : Luna: 2 are awake
= dogs : both asleep! : bad
Each of them followed the rule. And still, nobody guards the bees. They changed different things, so nobody noticed.
The answer: while Bello decides, he holds the list. Luna has to wait, and then she sees that only one is awake.
= dogs : Bello holds the list : amber
> dogs tom : Luna: only 1 is awake : ok
= dogs : Luna stays awake : ok

# Each Waits for the Other
Rosa holds the honey, and wants the candles. Tom holds the candles, and wants the honey. Both wait. For ever.
> shelf rosa : the honey
= tom : has the candles
> tom shelf : the honey, please : bad
= rosa : wants the candles : bad
The database sees this, and sends one of them back to begin again. So your program must be ready to try again.
> shelf tom : please begin again : amber
And it is even better if both always take the honey first. Then nobody can block the other.
= rosa : honey first : ok
= tom : honey first : ok

# What to Remember ~
Together, or not at all. That is the easy part.
> rosa shelf : both : ok
+ rosa cash : or neither : ok
The difficult part is working at the same time. Think about what the other one may do, between your reading and your writing.
> shelf tom : read
> tom shelf : write, if unchanged : ok
