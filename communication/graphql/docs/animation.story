title GraphQL
sub A nature park, a small phone, and a very big screen.
node phone 0 0 📱 Phone
node screen 0 2 🖥️ Big screen
node guide 1 1 🧭 Park guide
node trails 2 0 🥾 Trails
node cabinet 2 1 🗄️ Ranger cabinet
node weather 2 2 🌦️ Weather station

# Too Much, and Still Not Enough
A walker stands on a hill with a small phone. The app only needs the name of a trail, and how long it is.
> phone guide : Otter River?
But the answer is always the same, complete with a long description. That is too much.
> guide phone : 409 letters : bad
And the ranger's telephone number is not in it. So the app has to ask a second time. That is not enough.
> phone guide : and the ranger?
= phone : 2 questions : bad

# Ask for Exactly That
With GraphQL, the question itself says what should be in the answer. Name, and kilometres. Nothing else.
> phone guide : name, kilometres
> trails guide : Otter River
> guide phone : Otter River, 4 : ok
The answer has the same shape as the question.

# Everything in One Question
At the entrance, there is a big screen. It wants the trail, the ranger, and all the animals.
* screen
> screen guide : trail, ranger, animals
> trails guide : trail, animals
+ cabinet guide : Nora, 555-01
> guide screen : all in one answer : ok
One question, one answer. And the server did not have to be changed for the screen.

# A Question That Makes No Sense
The park has a list of everything that you can ask. It is called the schema. Somebody asks for the price of a trail. But trails have no price.
> phone guide : the price?
= guide : not in the schema : amber
> guide phone : there is no price : bad
The question is refused before anybody has to work for it.

# Tell the Park Something
You can also change something. A walker has seen a fox, and reports it.
> phone guide : I saw a fox!
> guide trails : fox: 3
The answer already has the new number. So nobody has to ask again.
> guide phone : fox: seen 3 times : ok

# One Part Is Missing
The app asks for a name, and the weather. But the weather station is asleep.
* weather
! weather
> phone guide : name, weather
> trails guide : Fox Hill
x weather guide : weather
You still get everything else, and a note that says what is missing. So the app can show what it has.
> guide phone : Fox Hill, weather: none : amber
= phone : better than nothing : ok

# Ten Trips to the Cabinet
Now a trap. The screen asks for ten trails, each with its ranger. The simple way opens the cabinet ten times.
> screen guide : 10 trails, with rangers
> guide cabinet : ranger?
> guide cabinet : ranger?
> guide cabinet : ...10 times : bad
It is better to collect all the names first, and then open it once.
= guide : collecting names : amber
> guide cabinet : these rangers, please
> cabinet guide : 1 time : ok

# A Question Without End
A trail has a ranger. The ranger has trails. They have rangers again. Somebody could ask for ever.
> phone guide : trails of the ranger of...
= guide : 8 levels deep! : bad
So the guide counts how deep a question goes. More than six levels, and it says no.
> guide phone : too deep : amber
If everybody may ask anything, you have to protect yourself.

# What to Remember ~
With GraphQL, the one who asks decides what is in the answer. That is wonderful when many different apps need different things.
> phone guide : a little
> guide phone : a little : ok
> screen guide : a lot
> guide screen : a lot : ok
But the server has more work, and must be careful. For one simple app, REST is enough.
