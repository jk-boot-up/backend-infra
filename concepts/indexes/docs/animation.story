title Indexes
sub Ten thousand lost things, and people whose train leaves in five minutes.
node traveller 0 1 🧳 Traveller
node clerk 1 1 🧑‍💼 Clerk
node cabinet 2 1 🗄️ Cabinet
node list 1 0 📑 Sorted list
node other 1 2 📋 Another list

# Look at Every Card
At the lost property office, every lost thing has a card. Ten thousand cards, in the order in which the things came in.
> traveller clerk : ticket 7777, please
The clerk has no idea where it is. So he looks through the whole cabinet. Two hundred pages, for one single card.
> clerk cabinet : page after page : amber
> cabinet clerk : 200 pages read : bad

# A Sorted List on the Side
So the clerk makes a list on the side. It contains only the ticket numbers, in order, and the place of each card.
* list
> cabinet list : number and place
In a sorted list, you never have to look at everything. One signpost, one page of the list, and then the right page in the cabinet.
> clerk list : where is 7777?
> list clerk : it is there : ok
> clerk cabinet : only this page : ok
Three pages, not two hundred. This list is called an index.
= clerk : 3 pages : ok

# Two Words in the Right Order
Another list is sorted by two words. First the kind of thing, and then the day. Like a phone book, with last names first, and then first names.
* other
= other : by kind, then day
Hats, of day one hundred and twenty? They stand right next to each other.
> clerk other : hats, day 120
> other clerk : here they are : ok
But everything of that day, of any kind? That is spread over the whole list. Like looking for everybody who is called Anna in a phone book.
> clerk other : all of day 120 : bad
> clerk cabinet : 200 pages again : bad
So the order of the words matters.

# The Answer Is Already There
On which days were gloves lost? The list tells where the thousand cards are, and the clerk fetches them all.
> other clerk : 1000 places
> clerk cabinet : 200 pages : amber
But wait. The day is already written in the list. Nobody needs the cards.
> clerk other : only the days, please
> other clerk : 11 pages : ok
= cabinet : not needed : ok
This is called a covering index.

# Almost Everything Is an Umbrella
Six of ten lost things are umbrellas. The clerk wants all of them, and uses the list.
> other clerk : 6000 places : amber
> clerk cabinet : nearly every page : bad
First the whole list, and then the whole cabinet anyway. That is more work than without the list.
= clerk : 261 pages : bad
> clerk cabinet : just read it all : ok
= clerk : 200 pages : ok
So a database that ignores your index is not stupid. It may have counted better than you.

# Every List Has Its Price
Why not make a list for everything? Because a new umbrella comes in, and has to be written into every single one.
> traveller clerk : an umbrella
> clerk cabinet : write
+ clerk list : write : amber
+ clerk other : write : amber
And the lists need space. Here, two lists are already as big as the cabinet itself.
= list : 100 pages : amber
= other : 100 pages : amber
= cabinet : 200 pages

# What to Remember ~
Make lists for the questions that people really ask.
> traveller clerk : a frequent question
> clerk list : quick : ok
And none for the others, because each list makes writing slower.
- other
= clerk : tidy : ok
