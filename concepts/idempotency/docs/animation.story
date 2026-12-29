title Idempotency
sub Grandma sends pocket money, and the line keeps breaking.
node grandma 0 1 👵 Grandma
node line 1 1 📞 Bad line
node bank 2 1 🏦 Bank
node leo 2 2 🐷 Piggy bank
node book 2 0 📒 Slip numbers

# The Line Goes Dead
Grandma sends Leo ten coins. She calls the bank, and the line goes dead. She hears nothing.
> grandma line : send 10
! line
= leo : 0 coins
Next time, the bank does hear her, and moves the money. But the answer gets lost. And again, she hears nothing.
^ line
> grandma line : send 10
> line bank : send 10
> bank leo : 10 coins
! line
= leo : 10 coins : ok
Both times she hears the same: silence. She cannot know if it worked.
= grandma : did it work? : amber

# She Tries Again
So she does what everybody would do. She tries again.
> grandma line : send 10
> line bank : send 10
> bank leo : 10 more
Now Leo has twenty coins. Leo is happy. Grandma is not.
= leo : 20 coins : bad
In a shop, this would be a customer who pays twice.

# A Number on the Slip
So Grandma writes a number on the slip: eighty one. She keeps this number, for every new try.
> grandma line : slip 81: send 10
> line bank : slip 81
The bank moves the money, and writes the number down, with its answer.
> bank leo : 10 coins : ok
> bank book : 81: sent 10
The answer is lost, and she tries again. The bank knows the number. It moves nothing, and just repeats the old answer.
> grandma line : slip 81: send 10
> line bank : slip 81
> book bank : 81 is done
> bank grandma : sent 10 : ok
= leo : still 10 : ok

# Two Clicks at Once
What if the same slip arrives twenty times, in the same moment? If the bank looked first, and wrote later, two of them could slip through.
> grandma bank : 20 clicks
So looking and writing is one single step. One of them wins, and all twenty get the same answer.
> bank book : look and write : ok
> bank leo : 10, only once : ok
> bank grandma : sent 10 : ok

# An Old Number, a New Wish
Somebody uses number eighty one again, but now for fifty coins. That cannot be the same wish. The bank refuses.
> grandma bank : slip 81: send 50
> book bank : 81 was for 10
> bank grandma : refused : bad
A second gift gets a number of its own.
> grandma bank : slip 83: send 5
> bank leo : 5 more : ok
= leo : 15 coins : ok

# Some Wishes Are Safe Anyway
Some wishes need no number. Make it twenty a month. You can say that three times, and it is still twenty.
> grandma bank : make it 20
> grandma bank : make it 20
= bank : 20 a month : ok
But add twenty is different. Say it three times, and it is sixty.
> grandma bank : add 20
> grandma bank : add 20
= bank : 60 : bad
A wish that can be repeated without harm is called idempotent.

# How Long to Remember
The bank cannot keep all numbers for ever. It keeps them for one day.
= book : 81, for one day : amber
After twenty three hours, a repeated slip is still recognized. After twenty five, it is forgotten, and Leo is paid again.
> grandma bank : 81, after 23 hours
> bank grandma : already done : ok
> grandma bank : 81, after 25 hours
> bank leo : 10 more : bad
So remember for longer than anybody will keep trying.

# What to Remember ~
When you hear nothing, you do not know what happened. You have to try again, so trying again must be safe.
> grandma bank : same number, again
> bank grandma : same answer : ok
Give each wish one number, and keep it for every try. Then it happens once, however often you ask.
= leo : exactly once : ok
