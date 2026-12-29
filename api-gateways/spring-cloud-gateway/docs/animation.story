title Spring Cloud Gateway
sub A music school, and a front door whose rules are written in Java.
node app 0 1 📱 School app
node gate 1 1 🚪 Gateway
node lessons 2 0 🎹 Lessons
node teachers 2 1 👩‍🏫 Teachers
node pay 2 2 💳 Payments

# Three Programs, One App ~
A music school has an app. Behind it are three programs: lessons, teachers, and payments.
* app lessons teachers pay
If the app had to know all three addresses, every change would mean a new app.
> app lessons : address 1
+ app teachers : address 2
+ app pay : address 3
So there is one front door for all of them. It is called a gateway. This one is written in Java, so its rules can be as clever as your own code.
> app gate : one address : ok

# One Address for Everything
The app asks for today's lessons. The gateway reads the beginning of the address, and knows where to go.
> app gate : /lessons/today
> gate lessons : /lessons/today
> lessons app : piano on Monday : ok
The same door, another path, and another program answers.
> app gate : /teachers/piano
> gate teachers : /teachers/piano
> teachers app : Ms. Lind : ok

# Old Addresses Still Work
Long ago, the teachers were called staff. Some old phones still ask for that.
> app gate : /staff/violin : amber
The gateway rewrites the address on the way. The program only ever sees the new one.
> gate teachers : /teachers/violin : ok

# Everyone Gets a Number
When something goes wrong later, how do you find one request among thousands?
> app gate : request
The gateway gives each one a number. It is a small piece of the school's own code, called a filter.
= gate : number 3 : ok
> gate lessons : request 3 : ok

# A Hiccup
The lessons program has a small hiccup, and fails twice.
> gate lessons : today? : amber
> lessons gate : error : bad
The gateway tries again. The third try works, and the app never knew.
> gate lessons : again : amber
> lessons app : piano on Monday : ok
= gate : 3 tries : ok

# Payments Are Down
The payments program is not hiccuping. It is really broken.
! pay
A strange error page would scare people. So the gateway gives a friendly answer instead: payments take a short break, your lesson is safe.
x gate pay : payment
> gate app : your lesson is safe : ok

# Leaving It Alone
Asking a broken program again and again only keeps it down. So after a few failures, the gateway stops asking for a while.
x gate pay : try
= gate : stop asking : amber
Twenty requests came in, but the broken program was asked only four times. This is a circuit breaker, like the fuse in your home.
= pay : asked 4 of 20 : amber
And the lessons still work. One broken part did not break the rest.
> gate lessons : today?
> lessons app : piano on Monday : ok

# What to Remember ~
One address in front, and many programs behind it. The rules live in Java code.
> app gate : one address
> gate lessons : the right program : ok
But every request goes through this door. So never do slow work in a filter, because everybody would have to wait.
= gate : keep it quick : ok
