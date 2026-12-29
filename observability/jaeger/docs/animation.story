title Jaeger
sub Flowers that take too long, and four teams who all say: it isn't us.
node you 0 1 💐 Customer
node shop 1 1 🏪 Shop
node stock 2 0 🌷 Stock room
node pay 2 1 💳 Payment
node van 2 2 🗺️ Delivery
node jaeger 3 1 🔎 Jaeger

# It Isn't Us ~
Someone orders flowers. The shop asks the stock room, the payment desk, and the delivery planner.
> you shop : flowers, please
> shop stock : flowers?
> shop pay : charge
> shop van : plan
Some orders take far too long. And every team says: it isn't us.
= stock : not us!
= pay : not us!
= van : not us!
Jaeger follows one request through all the programs, with a clock on every step.
> shop jaeger : my times
+ stock jaeger : my times
+ pay jaeger : my times
+ van jaeger : my times

# One Order, One Picture
Here is one order. It takes almost two seconds. The stock room needs twenty milliseconds.
> shop stock : find the flowers : ok
= stock : 20 ms : ok
The payment, forty.
> shop pay : charge the card : ok
= pay : 40 ms : ok
And then the delivery starts, and does not stop for a long time. All steps of one order together are called a trace.
> shop van : plan the delivery : amber
= van : 1900 ms : bad

# Where Did the Time Go?
Now nobody has to guess. The longest step is planning the delivery. And inside it, looking at the map.
> van jaeger : look at the map: 1890 ms : bad
= van : the map is slow : bad
The other teams can go home.
= stock : ok, not us : ok
= pay : ok, not us : ok

# Only the Slow Ones
There are twenty two orders. Most are quick. So we ask: show me only those that took more than a second.
> shop jaeger : 22 orders
Only one. That is the one worth looking at.
= jaeger : 1 slow order : amber

# Something Went Wrong
Another order did not arrive at all. We ask for traces with an error, and find it: the lilies.
> shop pay : lilies
= pay : the card has expired : bad
> pay jaeger : error : bad
The mark sits exactly at the step that failed. The card has expired.
= jaeger : lilies: card expired : ok

# Who Talks to Whom?
From all these traces, Jaeger also learns which programs there are. Delivery, payment, shop, and stock.
> shop stock : asks
+ shop pay : asks
+ shop van : asks
In a big company, nobody knows this by heart. Here, the map draws itself.
= jaeger : 4 programs seen : ok

# What to Remember ~
Jaeger shows the way of one request, with a clock on each step. So you see where the time went.
> you shop : one request
> shop van : slow step : bad
> van jaeger : here it is : ok
Keeping every trace is expensive. Many teams keep all the slow and broken ones, and only a few of the others. And be careful: a trace may contain names or addresses.
= jaeger : slow, broken, a few others : ok
