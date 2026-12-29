title Cassandra
sub Millions of parcels, and one question asked all day long.
node scan 0 0 📦 Parcel scanners
node you 0 2 🙋 Customers
node one 1 1 👁️ Table by parcel
node two 2 0 👁️ Table by place
node servers 2 2 🖥️ Many equal servers

# Where Is My Parcel? ~
A parcel company scans every parcel, again and again, on its way.
> scan one : beep : ok
> scan one : beep : ok
Millions of scans each day. And customers ask one thing, all day: where is my parcel now?
> you one : where is my parcel?
Cassandra spreads very large tables over many equal servers. No single one is the boss, so it is hard to stop.
> one servers : a share for each

# Every Scan Is a Row
Every scan is one new row. They may arrive in any order.
> scan one : hour 14: motorway
> scan one : hour 8: Lyon depot
> scan one : hour 21: Paris hub
But Cassandra keeps the rows of one parcel together, and sorted, with the newest first.
= one : P-100: Paris, motorway, Lyon : ok

# "Where Is My Parcel?"
So the big question is easy. Go to this parcel, and read the first row.
> you one : P-100?
Paris hub. It takes the same short time, whether there are a thousand parcels, or a billion.
> one you : Paris hub : ok

# The Wrong Question
Now someone asks something else: which parcels are in the Paris hub?
> you one : who is in Paris?
This table is sorted by parcel, not by place. Every server would have to search all its rows.
> one servers : search everything? : bad
Cassandra refuses. That sounds rude, but it protects you from a question that gets slower every day.
> one you : refused : bad

# A Second Table for a Second Question
The answer is a second table, with the same scans, but sorted by place.
> scan one : beep
+ scan two : beep : ok
Now the question about Paris is easy too. P one hundred, and P three hundred.
> two you : P-100, P-300 : ok
Storing things twice feels wrong at first. In Cassandra, it is normal: one table for each question.
= one : where is my parcel? : ok
= two : who is in Paris? : ok

# Two Drivers, One Parcel
Two drivers want to deliver the same parcel. Marc is first.
> scan one : Marc takes P-100 : ok
= one : P-100: Marc : ok
Lea is told: too late. The servers agree on this together. It takes a bit longer, so use it only where it matters.
x you one : Lea takes P-100
> one servers : do we all agree?

# A Code That Expires
The parcel waits in a locker. The code is four, seven, one, one.
> one you : code 4711 : ok
The code gets a time limit. When it is over, the code is gone, by itself.
= one : codes found: 0 : amber

# Counting Scans
How many scans were there in Paris? A special counter only goes up. Many scanners can add to it at the same time.
> scan two : +1
> scan two : +1
Twenty five scans, and nobody had to count rows.
= two : 25 scans : ok

# What to Remember ~
With other databases, you design the tables first, and ask later. With Cassandra, you write down the questions first.
= you : my questions first : ok
Then you make one table for each question. Plan that well, and it stays quick, however big it gets.
> you one : question 1 : ok
+ you two : question 2 : ok
