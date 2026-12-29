title PostgreSQL
sub A small bank that never leaves a job half done.
node anna 0 0 👩 Anna
node bruno 0 2 👨 Bruno
node bank 1 1 🐘 PostgreSQL
node m1 2 0 🏧 Cash machine 1
node m2 2 2 🏧 Cash machine 2
node clerk 2 1 🧑‍💼 Clerks

# A Small Bank ~
A small bank keeps its accounts in PostgreSQL. Money comes in, goes out, and moves between people.
> anna bank : money
+ bruno bank : money
For a bank, almost right is wrong. No cent may disappear, whatever happens.
= bank : every cent counts : ok

# Two Accounts
Anna has one hundred. Bruno has fifty.
= anna : 100
= bruno : 50
Anna tries to take out five hundred. But the table has a rule: no balance below zero. The database itself says no.
x anna bank : take out 500
= anna : refused, still 100 : bad

# Money Moves
Bruno sends eighty to Anna. That is two steps: one adds, and one takes away. He does not have enough.
> bruno bank : 80 to Anna
= bruno : not enough : bad
So everything is undone. Not even one of the steps is kept. This is a transaction.
> bank bruno : all undone : amber
= bruno : 50 : ok
= anna : 100 : ok
Then Anna sends thirty to Bruno. Both steps work, and both are kept.
> anna bank : 30 to Bruno
> bank bruno : 30 : ok
= anna : 70 : ok
= bruno : 80 : ok

# Two Cash Machines
Anna has one hundred. She takes ten here, and in the same moment, twenty there. Both machines see one hundred.
> bank m1 : 100
+ bank m2 : 100
They subtract, and write. The second one writes over the first: eighty. Ten have gone missing.
> m1 bank : 90
> m2 bank : 80 : bad
= bank : 80, but should be 70 : bad
So the first machine locks the row. The second has to wait. Then it sees the new balance, ninety, and ends at seventy. Correct.
> m1 bank : lock, 90 : ok
= m2 : waiting : amber
> bank m2 : 90 : ok
> m2 bank : 70 : ok
= bank : 70 : ok

# Finding One Payment
There are two hundred thousand payments. A clerk is looking for one.
> clerk bank : this one?
Without an index, PostgreSQL reads the whole table.
= bank : reads 200,000 rows : bad
With an index, it goes straight to the row.
= bank : straight to the row : ok
> bank clerk : found : ok

# A Bank Statement
A statement shows each payment, and the balance after it. Salary in, rent out, food out, and a small refund.
> anna bank : my statement?
The database can carry a running total from row to row. Nine hundred, four hundred, three hundred forty, three hundred sixty.
> bank anna : 900
> bank anna : 400
> bank anna : 340
> bank anna : 360 : ok

# Notes of Any Shape
Some notes about customers do not fit a table. One has a city, another a company.
= anna : city: Oslo
= bruno : company: Bakery
PostgreSQL stores such notes as they are, and can still search inside. Who lives in Oslo? Anna and Chloe.
> clerk bank : in Oslo?
> bank clerk : Anna, Chloe : ok

# Clerks Share the Letters
In the evening, several clerks share a pile of letters. The first takes letters one and two.
> bank clerk : letters 1, 2 : ok
The second clerk does not wait. The database skips the letters that are taken, and gives out three and four.
> bank clerk : letters 3, 4 : ok
No letter is handled twice, and none is left.
= clerk : letters left: 0 : ok

# What to Remember ~
PostgreSQL keeps its promises. A change happens completely, or not at all.
> anna bank : change
= bank : all or nothing : ok
When two programs change the same row, lock it first. And add an index for the questions you really ask, because each one makes writing a little slower.
= clerk : index: only if needed : amber
