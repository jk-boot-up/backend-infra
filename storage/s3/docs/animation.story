title Amazon S3
sub A wedding photographer, and a cloak room that never fills up.
node photo 0 1 📸 Photographer
node s3 1 1 🧥 Amazon S3
node couple 2 0 💑 The couple
node helper 0 2.3 🧑‍🎨 Assistants
node ice 2 2 🧊 Cheap archive

# Too Many Pictures ~
A wedding photographer keeps every picture, and every film. After two weddings, the laptop is full.
= photo : laptop full : bad
And one day, it might fall into the lake.
S three is a cloak room for files. You hand one over, with a name on it, and get it back whenever you want. No matter how big, or how many.
> photo s3 : a photo : ok
> s3 photo : the same photo : ok

# Handing In the Photos
Each photo has a long name. First the couple, then the picture.
> photo s3 : mia-and-tom/dance.jpg
> photo s3 : mia-and-tom/rings.jpg
> photo s3 : eva-and-lars/...
There are no real folders. But S three can list all names that begin the same way. So it looks like folders.
> photo s3 : mia-and-tom/ ?
> s3 photo : dance.jpg, rings.jpg : ok

# The Big Film
The film is big. If the connection breaks near the end, you would have to start all over again.
x photo s3 : the whole film
So it is sent in three pieces. If one fails, only that one is sent again.
> photo s3 : piece 1 : ok
> photo s3 : piece 2 : ok
> photo s3 : piece 3 : ok
You can also read just a few bytes from the middle. That is how a film can start at minute twenty.
> s3 photo : 6 bytes from the middle : ok

# Deleted by Mistake
The photo of the dance is deleted. By mistake!
> photo s3 : delete dance.jpg : bad
= photo : oh no! : bad
But versions are switched on. So S three only put a note on top: deleted. The old version is still below, and is brought back.
> s3 photo : dance.jpg : ok
= photo : phew : ok

# Two Assistants, One Name
Two assistants save a photo with the same name: group dot jpeg. The first one is saved.
> helper s3 : group.jpg, the first : ok
Normally, the second would write over it. But they say: only if there is none yet. So the second is refused.
x helper s3 : group.jpg, the second
= s3 : by the first : ok

# A Link for the Couple
The couple wants to see a photo. They have no account, and the photos are private.
x couple s3 : our rings?
So the photographer makes a signed link. It opens this one photo, for one hour.
> photo couple : link, for 1 hour
> couple s3 : link
> s3 couple : rings.jpg : ok

# Old Photos Cost Less
After a few months, nobody looks at the old photos any more. But they must be kept.
= s3 : old photos : amber
So there is a rule. After ninety days, they move to a cheaper archive. And deleted ones are kept for thirty more days.
> s3 ice : after 90 days : ok
= ice : cheap, but slower : ok

# What to Remember ~
S three keeps files by name, and never gets full.
> photo s3 : file and name : ok
New places are private. Keep it that way, and share with signed links. And remember, you pay for storing, for asking, and for sending data out.
> photo couple : signed link : ok
