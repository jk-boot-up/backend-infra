title DynamoDB
sub A small online game, with coins, scores and one shield too many.
node kai 0 0 🧑‍🎮 Kai
node mina 0 2 👧 Mina
node game 1 1 🎮 The game
node dynamo 2 1 🗂️ DynamoDB
node bill 2 2.2 🧾 The bill

# A Game Grows ~
A small online game keeps its players in DynamoDB, the key-value database of Amazon.
> kai game : hello
> game dynamo : store player kai
You give it a key, and it gives you an item. It does that just as quickly for ten items, as for ten billion.
> game dynamo : key: kai
> dynamo game : kai's data : ok

# A Player Signs Up
Kai signs up, and starts with one hundred coins. That is one item, with the key: Kai.
> kai game : sign me up
> game dynamo : kai: 100 coins : ok
= kai : 100 coins : ok

# All Matches of One Player
Kai plays three matches. Each one is stored under the same key, with a second part: the match number.
> game dynamo : kai, match 1: 120
> game dynamo : kai, match 2: 340
> game dynamo : kai, match 3: 510
So all matches of one player lie together. One short question brings them all, in order.
> game dynamo : all matches of kai?
> dynamo game : 120, 340, 510 : ok

# Spending Coins
A shield costs seventy coins. The game says: take seventy, but only if there are enough.
> game dynamo : take 70, if enough : ok
= kai : shield, 30 coins left : ok
Kai also wants a helmet, for seventy. The database checks, and refuses. No coin is ever spent twice.
x game dynamo : take 70, if enough
= kai : refused, still 30 : bad

# The Best Scores
Everyone wants to see the best scores. But the matches are sorted by player, not by points.
= dynamo : sorted by player : amber
So a second index sorts the same matches by points. Kai leads with five hundred and ten. Then Mina, with four hundred and eighty.
= dynamo : second index: by points : ok
> game dynamo : the top 3?
> dynamo game : 510, 480, 340 : ok

# Looking Everywhere
There are two ways to find four items. A query goes straight to the key. Four found, and four read.
> game dynamo : query : ok
= dynamo : read 4 : ok
A scan reads the whole table. Four found, but two hundred and six were read.
> game dynamo : scan : bad
= dynamo : read 206 : bad
You pay for what is read. So this difference ends up on the bill.
> dynamo bill : 206 instead of 4 : bad

# Trading a Sword
Mina sells her sword to Kai, for thirty coins. That is four changes, and they belong together.
> mina game : sword
+ kai game : 30 coins
> game dynamo : all together : ok
= kai : 0 coins, 1 sword : ok
= mina : 50 coins, 0 swords : ok
She tries to sell another one. She has none, and Kai has no coins. So nothing changes, for either of them.
x game dynamo : again?

# What to Remember ~
DynamoDB is quick, when you know the key. So think about your questions, before you choose the keys.
> game dynamo : key
> dynamo game : at once : ok
Use queries, not scans. Your players will not notice the difference on a small table, but your bill will.
= bill : query, not scan : ok
