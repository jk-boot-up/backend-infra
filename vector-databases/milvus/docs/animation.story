title Milvus
sub A shoe shop, where customers search with a photo.
node you 0 1 📷 Customer's photo
node model 1 1 🔢 Four numbers
node milvus 2 1 🦅 Milvus
node summer 3 0 👡 Summer shelf
node winter 3 2 👢 Winter shelf

# Shoes Like These ~
A customer sees nice shoes on the street, and takes a photo. How do you type that into a search box?
> you milvus : ??? : bad
A model turns the photo into numbers. Photos that look alike get numbers that are close to each other.
> you model : photo
= model : colour, height, sport, shine
Milvus stores very many of such number lists, and finds the closest ones.
> model milvus : four numbers
= milvus : what is close? : ok

# Shoes Become Numbers
Here, there are four numbers for each shoe. Colour, height, how sporty, and how shiny.
= model : colour, height, sport, shine
Five shoes, in two collections: summer, and winter.
> milvus summer : summer shoes : ok
+ milvus winter : winter shoes : ok

# "Something Like This"
The customer sends a photo of a red sports shoe.
> you model : red sports shoe
> model milvus : four numbers
Milvus looks for the nearest neighbours. The red runner is closest. Then comes the red sandal: same colour, but less sporty.
> milvus you : red runner : ok
> milvus you : red sandal : ok

# In My Size, Below 100
Nice, but the customer needs size forty two, and has less than a hundred.
> you milvus : like this, 42, under 100
Milvus only looks at shoes that fit. The red runner, and now a white sneaker.
= milvus : first: does it fit?
> milvus you : red runner : ok
> milvus you : white sneaker : ok

# Two Photos at Once
Another customer sends two photos together.
> you model : 2 photos
> model milvus : 2 lists of numbers
Milvus answers both in one trip. A red runner for the first, and a black boot for the second.
> milvus you : red runner, black boot : ok

# Only the Summer Shelf
A photo of a red boot. In the whole shop, the closest is, of course, the red boot.
> you milvus : photo of a red boot
> winter milvus : red boot : ok
But it is July. Search only the summer shelf. The winter shelf is not even opened. Now it is the red sandal.
> you milvus : summer only
> summer milvus : red sandal : ok
> milvus you : red sandal : ok

# Sold Out
The red runner is sold out, and is taken off the shelf.
= summer : red runner: sold out : amber
The same photo from before now finds the next best: the red sandal. Four shoes are left.
> you milvus : red sports shoe
> milvus you : red sandal : ok
= milvus : 4 shoes left

# What to Remember ~
A model turns pictures into numbers. Milvus finds the numbers that are close.
> you model : photo
> model milvus : numbers
> milvus you : the closest : ok
It is built for very large collections, and has many parts. For a smaller one, pgvector or Qdrant is easier to run.
= milvus : for very many : amber
