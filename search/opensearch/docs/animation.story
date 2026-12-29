title OpenSearch
sub Holiday homes near the beach, and an index rebuilt while guests are looking.
node guest 0 1 🏖️ Guests
node name 1 1 🏷️ The name "homes"
node old 2 0 📇 First index
node new 2 2 📇 Second index

# A Home for the Holidays ~
A website offers holiday homes. Guests want one near the beach, with a pool, and for the right price.
> guest name : near the beach, a pool
OpenSearch is a search engine. It began as a copy of Elasticsearch, and now goes its own way. It is good at text, at places on a map, and at counting.
> name old : search
> old guest : homes : ok

# Homes Near Me
Every home has its place on the map. The guest stands at the beach, and asks: what is close?
> guest old : near the beach?
Sea View is right there. City Room is five kilometres away. Pool House, forty nine.
> old guest : Sea View, 0 km : ok
> old guest : City Room, 5 km
> old guest : Pool House, 49 km : amber

# Within Five Kilometres
Now draw a circle around the beach, of five kilometres.
> guest old : within 5 km?
Only Sea View is inside. City Room is shown as five, but it is a tiny bit more.
> old guest : Sea View : ok
= old : City Room: just outside : amber

# With a Pool, and Quiet
Quiet, with a pool, and at most two hundred.
> guest old : quiet, pool, up to 200
Quiet is a word in the text. The pool is a yes or no. The price is a number. One question can mix them all.
= old : word, yes or no, number
> old guest : Pool House : ok

# Why Is This One First?
Two homes are quiet. Which one should be first?
> guest old : quiet
= old : 2 homes fit
The website adds its own taste: good ratings go up. So Pool House is first, and then Old Mill.
> old guest : 1. Pool House : ok
> old guest : 2. Old Mill

# Prices at a Glance
What does a home cost in each city?
> guest old : prices by city?
In Porto there are three, for eighty two on average. In Braga only one, for one hundred and fifty.
> old guest : Porto: 82 : ok
> old guest : Braga: 150

# Rebuilding Without Closing
A guest types gardens. The text says garden. Nothing is found.
> guest name : gardens
> name old : gardens
= old : nothing : bad
So we need an index that knows word forms. A second one is built, while the guests still use the first.
> old new : copy, with word forms
= new : getting ready : amber
Then only the name moves over. The guests notice nothing, except that gardens now finds Pool House.
> name new : now points here : ok
> guest name : gardens
> new guest : Pool House : ok

# What to Remember ~
Never let your programs use an index by its real name. Give it a second name, an alias. Then you can swap what is behind it.
> guest name : always this name : ok
> name new : whatever is best : ok
OpenSearch and Elasticsearch still look alike. But they are two projects now, so use the client library that belongs to each.
= new : its own client library : amber
