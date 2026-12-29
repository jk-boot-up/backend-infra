title Qdrant
sub A music app with an endless radio.
node you 0 1 🎧 Listener
node qdrant 1 1 🎯 Qdrant
node dance 2 0 💃 Dance Floor
node jog 2 1 🏃 Morning Jog
node letter 2 2 💌 Goodbye Letter

# An Endless Radio ~
A music app wants a radio that never ends. After each song, one that fits.
> you qdrant : more like this
The names of the songs do not help. You have to know how they sound.
= dance : fast and loud
= jog : fast and happy
= letter : slow and sad
Qdrant is a database made only for this: it stores points, with a few facts attached, and finds the closest ones.
= qdrant : what is close? : ok

# Songs on the Map
Every song gets three numbers. How fast, how sad, and how loud. Six songs are stored.
> dance qdrant : fast, loud
+ jog qdrant : fast, happy
+ letter qdrant : slow, sad
Now songs that sound alike are close together.
= qdrant : 6 songs : ok

# More Like This
The listener hears Run Run Run. What comes next?
> you qdrant : after Run Run Run?
Dance Floor is closest, and then Morning Jog.
> dance qdrant : closest : ok
> qdrant you : Dance Floor : ok
> qdrant you : Morning Jog : ok

# Family Mode
The children are in the kitchen. No explicit songs, please.
> you qdrant : nothing explicit
= dance : explicit : bad
Qdrant checks this while it searches, not afterwards. Otherwise, all of the closest songs might be forbidden, and nothing would be left.
x dance qdrant : closest
> qdrant you : Morning Jog : ok

# Like This, Not Like That
Rainy Window: yes, more. Run Run Run: please not.
> you qdrant : like Rainy Window : ok
> you qdrant : not like Run Run Run : bad
So Qdrant looks close to the first, and far from the second. Goodbye Letter.
> letter qdrant : here! : ok
> qdrant you : Goodbye Letter : ok

# Close Enough?
Somebody wants slow, happy, and very loud. Qdrant always finds the closest three. But none of them is good.
> you qdrant : slow, happy, very loud
> qdrant you : 3 answers, none good : amber
So we add a limit: only songs that are closer than three. Then the honest answer is: nothing.
> you qdrant : only if really close
> qdrant you : nothing fits : ok

# The Song Changes
A clean version of Dance Floor arrives. It takes the place of the old one.
= dance : clean version : ok
> dance qdrant : updated : ok
And in family mode, it may be played again.
> you qdrant : family mode
> qdrant you : Dance Floor : ok

# What to Remember ~
Qdrant finds what is close, and looks at your conditions while it searches.
> you qdrant : like this, but clean
> qdrant you : a song that fits : ok
The closest is not always close. So set a limit. And in a real app, the numbers come from a model that has listened to the song.
= qdrant : close enough? : amber
