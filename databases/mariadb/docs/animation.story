title MariaDB
sub Flats for rent, and a table that remembers the past.
node office 0 1 🏢 Rental office
node maria 1 1 🦭 MariaDB
node now 2 0 📄 Rents today
node past 2 2 🕰️ Rents in the past

# What Was the Rent? ~
An office rents out flats. Rents change, and months later, somebody always asks: what was it back then?
> office now : new rent
With an ordinary table, the old value is simply gone. It has been written over.
= now : the old rent? gone : bad
MariaDB grew out of MySQL, and has an idea of its own: a table that remembers what every row looked like in the past.
> maria now : today
+ maria past : before : ok

# The Rent Goes Up
Flat A one was seven hundred. Now it is seven hundred and fifty.
> office maria : A1: 750
> maria now : A1: 750 : ok
The old row is not thrown away. It moves into the past, with a note of when it was true.
> now past : A1: 700 : amber

# "What Was It Before?"
In a question, you can name a moment. Show me the table, as it was in spring.
> office maria : as of spring?
> past office : 700 : ok
And in summer?
> office maria : as of summer?
> now office : 750 : ok

# A Flat Is Deleted by Mistake
Someone deletes flat B two, by mistake. Only A one is left in the list.
> office maria : delete B2 : bad
= now : only A1 : bad
But the past still knows it. One command copies it back, just as it was.
> past now : B2: 850 : ok
= now : A1, B2 : ok

# The History of One Flat
What happened to flat A one over time? One question shows all versions.
> office maria : the history of A1?
Seven hundred, seven hundred and fifty, seven hundred and eighty.
> past office : 700
> past office : 750
> now office : 780 : ok

# Numbering the Contracts
Flats and garages are in different tables. But every contract needs its own number, across both.
> office maria : a flat for Iris
= maria : contract 1001 : ok
A shared counter hands out the numbers. A garage for Hugo: one thousand and two. A flat for Pia: one thousand and three.
> office maria : a garage for Hugo
> office maria : a flat for Pia
= maria : 1002, 1003 : ok

# Asking While Writing
Hugo leaves. The office deletes his contract, and wants to know what exactly was removed.
> office maria : delete Hugo's
Normally, you would have to ask first, and then delete. Here, the same step gives the answer.
> maria office : removed: 1002, Hugo : ok

# What to Remember ~
MariaDB can keep the past of a table, so that old answers are never lost.
> now past : the old row : ok
But history grows with every change. In a real system, delete very old versions after a while. And it is no longer the same as MySQL, so test before you swap one for the other.
= past : clean up sometimes : amber
