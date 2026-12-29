title Solr
sub A town library puts its catalogue online.
node reader 0 1 🤓 Readers
node solr 1 1 ☀️ Solr
node books 2 0 📚 The books
node desk 2 2 🧑‍🏫 Library desk

# A Town Library ~
A town library puts its catalogue online. Readers want to search by any word.
> reader solr : anything about sailing?
They want to narrow the list by clicking. And they want to see why a book was found.
= reader : why this one?
Solr is a search server, with a long history in libraries, shops and archives.
> books solr : the catalogue : ok

# Describing the Books
First, we describe the books. Five fields: the title, the text, the year, and so on.
> desk solr : five fields
So Solr knows what is a text, and what is a number. Then four books are added.
> books solr : 4 books : ok
= solr : 4 books, 5 fields : ok

# Searching by Any Word
A reader types sailing.
> reader solr : sailing
Two books. Sailing Alone has it in the title. The Island Doctor has a doctor, who sails to work. Solr knows that these words belong together.
> solr reader : Sailing Alone : ok
> solr reader : The Island Doctor : ok

# Narrow It Down
Next to the list, Solr shows how many books are on each shelf. One hobby, one novel, two travel. These are called facets.
> solr reader : hobby 1, novel 1, travel 2
The reader clicks on travel, and on the nineties. Only one is left.
> reader solr : travel, the nineties
> solr reader : Sailing Alone : ok

# Show Me Why
Why was this book found? Solr marks the word in the text.
> reader solr : doctor
A doctor sails to work every day. The word doctor stands out, and the reader sees at once if it is the right book.
> solr reader : A [doctor] sails to work : ok

# One Book Is Lent
Somebody takes Knots for Sailors home. Only one small thing changes.
> desk solr : lent: yes : ok
The desk does not send the whole book again. The year is still two thousand and eleven.
= solr : year: still 2011 : ok

# Not Yet Published
A new book about kites is added. Readers search for it, and find nothing.
> desk solr : new book: Kites
> reader solr : kites?
= solr : not yet visible : amber
New books only become visible with a commit. So the desk can add a hundred, check them, and then show all at once.
> desk solr : commit : ok
> solr reader : Kites : ok

# What to Remember ~
You describe your fields, and Solr does the finding, the counting, and the marking.
> reader solr : a word
> solr reader : found, counted, marked : ok
It can run alone, or on several servers together. But like other search engines, it should not hold the only copy of your books.
= books : the real home : ok
