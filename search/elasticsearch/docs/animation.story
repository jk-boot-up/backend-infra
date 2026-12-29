title Elasticsearch
sub An online bookshop, and people who cannot spell garden.
node you 0 1 🙋 Customers
node shop 1 1 🔍 Search box
node es 2 1 📚 Elasticsearch
node db 2 2.2 🗃️ Database

# Nothing Found ~
An online bookshop has a search box. People type what they think, and not what the book says.
> you shop : gardn
A normal database compares letter by letter. So it says: nothing found.
> shop db : gardn
> db you : nothing found : bad
Elasticsearch finds text the way people type it. With other word forms, with mistakes, and with the best answer first.
> shop es : gardn
> es you : books about gardens : ok

# Putting Books on the Shelf
Five books go on the shelf. The database stays the real home. This is a copy, for searching.
> db es : 5 books
Elasticsearch takes the texts apart into words, and notes for each word where it appears. Like the index at the back of a book.
= es : word by word : ok

# "Cooking" Finds "Cook"
A customer types cooking. But the book says cook.
> you shop : cooking
> shop es : cooking
Elasticsearch cuts words down to their stem. So cook and cooking are the same.
= es : cooking = cook : ok
> es you : Cook Something Easy : ok
> es you : Bread at Home : ok

# "Gardn"
Now the spelling mistake: gardn. Exactly as typed, there is nothing.
> shop es : gardn, exactly
= es : nothing : bad
But we may allow one wrong letter. Then there are two books about gardens.
> shop es : one mistake allowed
> es you : 2 books : ok

# The Best Answer First
Train detective. Two books fit, but not equally well.
> you shop : train detective
> shop es : train detective
Each gets a score. The Night Train has both words, so it comes first. Then, Murder in the Garden.
> es you : 1. The Night Train : ok
> es you : 2. Murder in the Garden

# Under 20, Please
A customer wants cook, only in food, and for less than twenty.
> you shop : cook, food, under 20
The word decides how good a book fits. The filters only say yes or no, and that is very quick.
= es : a score, and two filters
> es you : Bread at Home : ok

# How Many of Each Kind?
On the side of the page, the shop shows how many books there are of each kind.
> shop es : how many of each?
Two crime, two food, one nature. It counts in the same step as it searches.
> es shop : crime 2, food 2, nature 1 : ok

# While You Type
Three letters are enough: m, u, r.
> you shop : mur...
Elasticsearch has prepared the beginnings of the words. So the answer is there, before you finish typing.
> shop es : mur...
> es you : Murder in the Garden : ok

# Where Is My New Book?
A new book is added: Whales. The shop searches for it at once, and finds nothing.
> db es : Whales
> shop es : whales?
= es : not yet : bad
By its number, it is already there. But the search only sees new books after a short refresh, usually once a second.
> shop es : by its number: here : ok
= es : after a refresh: found : ok
> es you : Whales : ok

# What to Remember ~
Elasticsearch understands how people search, and puts the best answer first.
> you shop : almost any word
> es you : the best answer : ok
But it is a search index, not the only home of your data. Keep the books in a database, and copy them here.
> db es : a copy : ok
