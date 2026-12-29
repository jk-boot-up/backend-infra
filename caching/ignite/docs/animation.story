title Apache Ignite
sub An airline, a seat map, and two passengers who want the same seat.
node web 0 0 🌐 Website
node office 0 2 📊 Office
node ignite 1 1 🔥 Ignite, in memory
node yuki 2 0 👩 Yuki
node ben 2 2 👨 Ben

# Seats for Sale ~
An airline sells seats on a flight. The website must find one seat very quickly.
> web ignite : seat 20C?
The office wants something else: long questions about all seats.
> office ignite : how much did we earn?
Often, that means two systems. Apache Ignite keeps the data in memory, and answers both.
= ignite : one place for both : ok

# The Seat Map
The seat map is a table, as in any database. Which seats are free?
> web ignite : free seats?
One A, in business, for four hundred. And twenty D, in economy, for ninety.
> ignite web : 1A: 400 : ok
> ignite web : 20D: 90 : ok

# One Row, Two Doors
There are two ways to the same row. The website knows the seat number, so it goes straight there, by key.
> web ignite : key: 20C
> ignite web : Raj : ok
The office asks in SQL, the language of databases. It gets the same answer, because it is the same row.
> office ignite : SQL: who has 20C?
> ignite office : Raj : ok

# A Report for the Office
Now a report: for each class, how many seats are sold, and what did they bring in?
> office ignite : sold, by class?
Business sold one, for four hundred. Economy sold one, for one hundred and two.
> ignite office : business: 1, 400 : ok
> ignite office : economy: 1, 102 : ok

# Two Passengers, One Seat
Yuki and Ben both want seat twenty D.
= yuki : I want 20D
= ben : I want 20D
Yuki is a little earlier. The seat is booked.
> yuki ignite : 20D, please
> ignite yuki : booked : ok
Ben hears the truth: sorry, taken by Yuki. One seat, one passenger.
> ben ignite : 20D, please
> ignite ben : taken by Yuki : bad

# The Card Is Declined
Ben chooses one A instead, and orders steak. Two changes, that belong together.
> ben ignite : seat 1A
> ben ignite : one steak
Then his card is declined. A seat without a payment, or a steak without a seat, would be nonsense.
= ben : card declined : bad
So everything is taken back in one go. The seat belongs to nobody, and no meal is ordered. This is a transaction.
> ignite ben : all undone : amber
= ignite : 1A free, 0 meals : ok

# What to Remember ~
Ignite is a database that keeps its data in memory, over several servers. You can ask by key, or with SQL.
> web ignite : by key : ok
+ office ignite : with SQL : ok
Be careful with examples from the web. Ignite was redesigned, and the old ones often do not fit any more.
= ignite : check how old it is : amber
