title Saga
sub A school trip, three companies, and no way to book them all at once.
node school 0 1 🏫 School
node planner 1 1 🧑‍🏫 Planner
node diary 1 2 📔 Diary
node bus 2 0 🚌 Bus
node museum 2 1 🦕 Museum
node lunch 2 2 🍝 Restaurant

# A Trip in Three Calls
A class of thirty wants to go on a trip. It needs a bus, a museum, and a lunch. That is three companies, and three calls.
> school planner : a trip, please
> planner bus : 30 seats
> planner museum : 30 tickets
> planner lunch : 30 meals
Today, everybody says yes. The trip is on.
> bus planner : yes : ok
+ museum planner : yes : ok
+ lunch planner : yes : ok
> planner school : trip is on : ok

# No Room for Lunch
But another day, the restaurant is full. The bus and the museum are already booked.
= bus : booked: 30
= museum : booked: 30
> planner lunch : 30 meals
> lunch planner : no room : bad
If nobody does anything, the school pays for a trip that never happens.
= bus : 30, for nothing : bad
= museum : 30, for nothing : bad

# Undo, Last One First
So every booking has its opposite: a cancellation. When one step fails, the planner goes back, and cancels the last one first.
= lunch : no room : bad
> planner museum : cancel : amber
> planner bus : cancel : amber
At the end, nothing is booked any more. The trip is off, but everything is tidy.
= museum : 0 : ok
= bus : 0 : ok
> planner school : trip is off : amber
Many steps, each with a way back. That is a saga.

# Nobody Picks Up
What if the museum does not answer the phone, just when we want to cancel?
x planner museum : cancel
x planner museum : cancel
Giving up is not allowed here. The planner calls again and again, until it works.
> planner museum : cancel : ok
> planner bus : cancel : ok
= museum : 0 : ok
= bus : 0 : ok

# The Planner Falls Ill
On Monday, the planner makes two calls, and then falls ill. But every step was written in a diary.
* diary
> planner bus : 30 seats : ok
> planner museum : 30 tickets : ok
> planner diary : bus, museum
! planner
On Tuesday, a colleague reads the diary. She sees what is done, and what is missing. She only calls the restaurant.
^ planner
> diary planner : lunch is missing
> planner lunch : 30 meals : ok
Nothing is forgotten, and nothing is booked twice.
> planner school : trip is on : ok

# What Others Can See
There is one weakness. While the planner is still calling, the bus already looks full.
> planner bus : 30 seats
= bus : full, for now : amber
Another class asks for the bus, and is sent away. A minute later, our trip may be cancelled, and the bus is free again.
> school bus : a bus for us?
> bus school : no room : bad
Everybody can see the half finished work. A database transaction would hide it. A saga cannot.

# What to Remember ~
When one job needs several companies, or several systems, book them one by one, and know how to undo each step.
> planner bus : book : ok
> planner museum : book : ok
> planner bus : or cancel : amber
Keep a diary, so that somebody else can carry on. And if everything is in one database, just use a transaction. That is simpler.
= planner : a diary for every step : ok
