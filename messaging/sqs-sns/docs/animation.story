title Amazon SQS and SNS
sub A bakery with a waiting line and a loudspeaker.
node web 0 0.5 🛒 Bakery website
node sqs 1 0 📥 SQS, the line
node baker 2 0 👩‍🍳 Baker
node boss 3 0 🧑‍💼 The boss
node sns 1 2 📢 SNS, loudspeaker
node shop 2 2 🏪 Shop
node driver 3 2 🚚 Driver

# A Small Bakery ~
A bakery takes orders on its website. The oven can only do one after another.
> web baker : cake!
> web baker : cake!
= baker : too many at once! : bad
So orders wait in a line. That is S Q S, a queue run by Amazon.
> web sqs : cake : ok
> sqs baker : one at a time : ok
And when a cake is ready, several people should hear about it. For that, there is S N S, a loudspeaker.
> sns shop : a cake is ready
+ sns driver : a cake is ready

# An Order Waits in Line
An order for a lemon cake comes in, and waits.
> web sqs : lemon cake
= sqs : 1 waiting : amber
The baker takes it, bakes it, and only then crosses it off.
> sqs baker : lemon cake
> baker sqs : done : ok
= sqs : 0 waiting : ok

# The Baker Faints
Next: an apple pie. The baker takes it, and faints.
> sqs baker : apple pie
! baker
The order is not gone. It is only hidden for a while, so that nobody else starts on it too.
= sqs : apple pie: hidden : amber
It was never crossed off. So after a moment, it shows up again, and a second baker finds it.
= sqs : apple pie: back : ok
^ baker
> sqs baker : apple pie : ok

# A Cake That Never Works
A cake with ninety candles. It burns. They try again, and it burns again.
> sqs baker : 90 candles
= baker : burnt! : bad
> sqs baker : 90 candles, again : amber
= baker : burnt again! : bad
After two tries, the order is put aside for the boss, so it does not block the oven. That is a dead letter queue.
> sqs boss : 90 candles : amber
= baker : free for the next : ok

# Click, Click, Click
An impatient customer clicks three times.
> web sqs : order : amber
> web sqs : order : amber
> web sqs : order : amber
All three clicks carry the same number. This special kind of line knows it, and keeps only one.
= sqs : 1 order in line : ok

# "The Cake Is Ready!"
The lemon cake is picked up. The apple pie is delivered. The bakery says each thing only once, into the loudspeaker.
> web sns : lemon cake: picked up
> web sns : apple pie: delivered
The shop hears both.
> sns shop : lemon cake : ok
> sns shop : apple pie : ok
= shop : 2 messages : ok

# Only Deliveries, Please
The driver does not care about cakes that are picked up. So he gives the loudspeaker a filter: only deliveries.
= driver : only deliveries
> sns driver : apple pie : ok
One message for the driver, and it is the right one.
= driver : 1 message : ok

# What to Remember ~
S Q S is a waiting line. One message, for one worker. S N S is a loudspeaker. One message, for everybody who listens.
> web sqs : work
> web sns : news
Now and then, a message comes twice. So doing it twice must do no harm. And it must stay hidden for longer than the work takes.
= sqs : hidden longer than baking : amber
