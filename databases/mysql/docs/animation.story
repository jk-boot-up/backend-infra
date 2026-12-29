title MySQL
sub An online pizza place with two stubborn cooks.
node guest 0 0 🙋 Guests
node nina 0 2 👩‍🍳 Nina
node luca 2 2 👨‍🍳 Luca
node mysql 1 0.6 🐬 MySQL
node orders 2 0 🧾 Orders
node stock 1 2.2 🍅 Stock

# A Pizza Place Goes Online ~
A pizza place takes orders on its website. It needs to remember customers, orders, and what is in the kitchen.
> guest mysql : one margherita
MySQL keeps all that in tables. It is one of the most used databases for websites, and needs little to set up.
> mysql orders : store : ok
+ mysql stock : count : ok

# The First Orders
Sofia and Mateo order. Every order belongs to a real customer.
> guest mysql : Sofia: margherita
> guest mysql : Mateo: funghi
> mysql orders : stored : ok
Then comes an order for customer ninety nine. There is no such customer, so MySQL refuses it.
x guest mysql : customer 99: diavola

# A Delivery of Tomatoes
Twenty tomatoes arrive. They are not in the list yet, so MySQL adds them.
> mysql stock : 20 tomatoes
= stock : tomatoes: 20 : ok
Fifteen more arrive. Now they are in the list, so the number goes up. It is one command for both cases.
> mysql stock : 15 more
= stock : tomatoes: 35 : ok

# Two Cooks Wait for Each Other
Luca holds the tomatoes, and wants the cheese. Nina holds the cheese, and wants the tomatoes.
> stock luca : tomatoes
+ stock nina : cheese
= luca : waiting for cheese : amber
= nina : waiting for tomatoes : amber
They would wait forever. This is called a deadlock.
= stock : nobody moves : bad
MySQL notices, and sends one cook back. The other can finish. Then the first tries again, and both pizzas are made.
> nina stock : cheese back : amber
> stock luca : cheese : ok
= luca : pizza ready : ok
> stock nina : both : ok
= nina : pizza ready : ok

# Searching the Menu
A guest types: mushrooms. The pizza is called funghi, but the word is in its description. Found.
> guest mysql : mushrooms
> mysql guest : funghi : ok
Another wants tomato, but no salami. The search understands that too: margherita.
> guest mysql : tomato, no salami
> mysql guest : margherita : ok

# Pizza of the Week
Which pizza sold best? MySQL counts the orders, and gives each pizza a rank.
> orders mysql : count
Diavola is first, with three. Then funghi, and then margherita.
> mysql guest : 1. diavola : ok
> mysql guest : 2. funghi
> mysql guest : 3. margherita

# Finding One Order
There are fifty thousand old orders. Someone calls, and gives only a phone number.
> guest mysql : my phone number is...
Without an index, MySQL reads the whole table.
> mysql orders : read everything : bad
With an index, it goes straight to the right row.
> mysql orders : straight there : ok
= orders : found : ok

# What to Remember ~
MySQL keeps tables, checks your rules, and finds things quickly.
> guest mysql : order
> mysql orders : checked and stored : ok
A deadlock is not a fault in the database. Always take things in the same order, and be ready to try again.
= luca : tomatoes first : ok
= nina : tomatoes first : ok
