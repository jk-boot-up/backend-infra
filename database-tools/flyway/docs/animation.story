title Flyway
sub A swimming club, two computers, and a table that keeps changing.
node nora 0 1 🧑‍💻 Nora
node notes 1 1 🗒️ Change notes
node office 2 0 🖥️ Office computer
node pool 2 2 💻 Pool computer
node old 1 2 🗄️ Old table

# Changed by Hand
A small swimming club keeps its members in a table. There is one computer in the office, and one at the pool. Now the club also wants telephone numbers.
> nora office : add phone : ok
= office : id, name, phone : ok
Nora changes the office computer by hand. And then the telephone rings, and she forgets the other one.
= pool : id, name : bad
Now the program works in the office, and breaks at the pool.

# Change Notes
So from now on, every change is written on a note, with a number. Flyway carries out the notes, one after the other.
* notes
> nora notes : 1, 2, 3
> notes office : 1: members : ok
> notes office : 2: phone number : ok
> notes office : 3: first members : ok
And it writes in a little book which ones are done. The book is in the database itself.
= office : done: 1, 2, 3 : ok

# A New Computer
Now comes an empty computer. It simply reads the same notes, from the beginning.
> notes pool : 1, 2, 3 : ok
And at the end, both tables are exactly the same.
= office : id, name, phone : ok
= pool : id, name, phone : ok

# Nothing to Do
What happens if the program starts again? Flyway looks into the book. All three are done, so there is nothing to do.
> notes office : anything new?
> office notes : all done : ok
That is why you can run it at every start.

# Somebody Rewrites a Note
Somebody opens note number two, and changes it. But it was carried out long ago. On this computer, the change would never happen.
> nora notes : change note 2 : bad
Flyway remembers a fingerprint of every note. It sees the difference, and refuses to start.
> notes office : note 2?
> office notes : that is not my note 2! : bad
So never change an old note. Write a new one.

# A Note with a Mistake
Note four has a typing mistake. Flyway stops at once, so that nothing builds on half a change.
> notes pool : 4: birthday
= pool : stopped : bad
Correct the note, tell Flyway to tidy up, and try again.
> nora notes : corrected : ok
> notes pool : 4: birthday : ok
= pool : now with a birthday : ok

# Without Closing the Club
The club wants first name and last name in two columns. But the old program is still running, and it needs the old one. So first, only add something.
> notes office : add first, last : ok
Now the old program finds what it needs, and the new program too.
= office : old and new, both work : ok
Days later, nobody uses the old column any more. Only then, take it away.
> notes office : remove the old name : amber
= office : first, last : ok

# A Table Without Notes
Then somebody finds an old table, made by hand, with members in it. Flyway does not dare to touch it.
* old
> notes old : ? : amber
So you tell it: this is how it looks after note one. From there, it carries on, and nobody is lost.
> nora old : this is after note 1
> notes old : 2, 3 : ok
= old : members still there : ok

# What to Remember ~
Never change a database by hand. Write a note, give it a number, and let the program carry it out, in the same order everywhere.
> notes office : the same : ok
+ notes pool : the same : ok
Never change a note that is done. And when others are still working, first add, and remove later.
