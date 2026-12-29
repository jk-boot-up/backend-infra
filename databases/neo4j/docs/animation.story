title Neo4j
sub A metro network, where the lines matter as much as the dots.
node harbour 0 1 ⚓ Harbour
node market 1 1 🧺 Market
node castle 2 0 🏰 Castle
node park 1.6 2 🌳 Park
node uni 2.6 2 🎓 University
node zoo 3 0.6 🦁 Zoo

# Dots and Lines ~
A city has a metro. The stations are dots, and the tracks are lines between them.
* harbour market
> harbour market : track
In a normal database, every step along a line costs another search. How do I get from here to there becomes a very long question.
* castle zoo
> market castle : step?
> castle zoo : step?
Neo4j stores the dots, and the lines too. So it can simply walk along them.
> harbour market : walk : ok
> market castle : walk : ok
> castle zoo : walk : ok

# Drawing the Network
Six stations, and six tracks. That is the whole map.
* harbour market castle park uni zoo
> harbour market : track
+ market castle : track
+ castle zoo : track
+ market park : track
+ park uni : track
+ uni zoo : track
Each track also knows how many minutes it takes.
= market : 6 stations, 6 tracks : ok

# From the Harbour to the Zoo
A traveller wants to go to the zoo, with as few stops as possible.
= harbour : start
= zoo : the goal
Harbour, market, castle, zoo. It takes twenty minutes.
> harbour market : go : ok
> market castle : go : ok
> castle zoo : go : ok
= zoo : 20 minutes : ok

# The Quickest Way
Fewest stops is not always quickest. What if we count the minutes?
= castle : slow tracks here : amber
Then the way goes by the park and the university. One more stop, but only eleven minutes.
> harbour market : go : ok
> market park : go : ok
> park uni : go : ok
> uni zoo : go : ok
= zoo : 11 minutes : ok

# A Station Is Closed
The park station is being repaired.
! park
Ask the same question again, but leave out closed stations. Neo4j finds the other way: over the castle, in twenty minutes.
x market park : go
> market castle : go : ok
> castle zoo : go : ok
= zoo : 20 minutes : ok

# Drawing It Twice
Somebody enters the same track a second time. Now there might be two.
^ park
> harbour market : same track again : amber
But the command says: only make it, if it is not there. So there are still six stations, and six tracks.
= market : still 6 and 6 : ok

# The Busiest Crossing
Which station matters most to the network? Simply count the tracks at each one.
> market harbour : 1
> market castle : 2
> market park : 3
The market, with three. If it closes, the city has a problem.
= market : 3 tracks : ok

# "People Who Went Here Also Went There"
Neo4j can also store people, and where they have been. What could Gus visit next?
= zoo : Gus was here
We walk from Gus to people who liked the same places, and then on, to what else they liked. The castle was liked by two of them. The park by one.
= castle : liked by 2 : ok
= park : liked by 1

# What to Remember ~
Use a graph, when the connections are what you ask about, and you do not know how many steps the answer needs.
> harbour market : step : ok
> market park : step : ok
> park uni : step : ok
Other databases can answer such questions too. But each step makes the question longer, and slower.
= market : follow the lines : ok
