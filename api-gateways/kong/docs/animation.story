title Kong
sub Weather for sale, and somebody at the door who checks the customers.
node sailor 0 0 ⛵ Hobby sailor
node airport 0 1 ✈️ Airport
node kong 1.2 1 🦍 Kong, at the door
node weather 2.4 1 🌦️ Weather program
node thief 0 2 🥷 Stranger

# Weather for Sale ~
A small company sells weather data. The program that knows the weather is simple, and it trusts everybody.
* weather
> weather sailor : anything you like
That is not a good way to do business. Who is asking? May they do that? How often?
= weather : I trust everybody : bad
Instead of teaching all this to the weather program, they put Kong at the door.
* kong
= kong : I check first : ok

# No Key, No Weather
A stranger asks for the weather, without a key. Kong says no. The number for that is four hundred and one: I do not know you.
> thief kong : weather?
> kong thief : 401 : bad
A made-up key does not help either.
> thief kong : made-up key
> kong thief : 401 : bad
The sailor has a real key. Kong opens the door, and the answer is: sunny.
> sailor kong : my key : ok
> kong weather : weather?
> weather sailor : sunny : ok

# Who Is Asking?
The weather program would still like to know who is asking. Kong tells it: this is the hobby sailor.
> sailor kong : my key
> kong weather : it is hobby-sailor : ok
But it takes the key away first. A program that never sees the key can never lose it.
= kong : keeps the key : ok
= weather : knows the name only : ok

# Free and Paid
The sailor uses the free offer, with only a few questions. Now he asks ten more times.
> sailor kong : 10 questions
Four are answered. Six are over the limit.
= sailor : 4 answered, 6 refused : amber
The airport pays, and may ask much more. A hundred questions, and a hundred answers.
> airport kong : 100 questions
= airport : 100 answered : ok

# Only for the Airport
Storm warnings are only for those who pay. The sailor has a real key, but it does not fit this door.
> sailor kong : storm warnings?
> kong sailor : 403 : bad
Four hundred and three means: I know you, but you may not do this.
= sailor : known, not allowed : amber
The airport may.
> airport kong : storm warnings?
> kong airport : here you are : ok

# The Same Question Again
The airport asks for today's weather, fifty times in a row. The answer does not change that quickly.
> airport kong : today? 50 times
So Kong asks the program only once, and keeps a copy for the others.
> kong weather : today? once
= kong : a copy of the answer : ok
> kong airport : 50 answers : ok

# A Small Repair on the Way
The weather program expects a word that old customers never send: which units they want.
> airport kong : weather, no units
Kong simply adds it on the way. Celsius. Nobody had to change their program.
> kong weather : units: celsius : ok

# What to Remember ~
Kong stands in front of a service, and does the chores: who are you, may you do this, and how often.
> sailor kong : key
> kong weather : checked : ok
Real keys never belong in a file next to the code. And if you run several Kongs, they need one shared place to count.
= kong : one shared counter : ok
