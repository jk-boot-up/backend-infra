title Pulsar
sub An animal clinic, where every group of readers shares the work in its own way.
node door 0 1 🐾 Clinic entrance
node pulsar 1 1 📡 Pulsar
node screen 2 0 📺 Waiting room
node vets 2 1 🩺 Vets
node chief 2 2 👩‍⚕️ Chief vet

# An Animal Clinic ~
All day long, an animal clinic sends out messages. A dog has arrived. A cat needs a pill. A parrot can go home.
> door pulsar : dog Rufus
> door pulsar : cat Minka
> door pulsar : parrot Coco
One screen must show everything in order. The vets want to share the work. How can one messenger do both?
* screen vets
Pulsar keeps messages like a log, and hands them out like a queue. Each group of readers chooses how to share.
> pulsar screen : in order : ok
+ pulsar vets : shared : ok

# The Waiting Room Screen
The screen shows them in the right order: Rufus, Minka, Coco.
> pulsar screen : dog Rufus
> pulsar screen : cat Minka
> pulsar screen : parrot Coco : ok
It is alone in its place, so the order is safe. A second screen wants the same place, and is refused.
x chief pulsar : second screen

# What Happened This Morning?
Somebody missed the beginning. The messages are still there, so the screen simply goes back to the start.
> screen pulsar : back to the start
> pulsar screen : dog Rufus
> pulsar screen : cat Minka
> pulsar screen : parrot Coco : ok

# Three Vets Share the Work
Now there are thirty treatments, and three vets. Here, the order is not important, but speed is.
> door pulsar : 30 treatments
Each treatment goes to one of them. Together they do all thirty, and nobody sits around.
> pulsar vets : one for each : ok
= vets : 30 done, all three busy : ok

# The Same Nurse for Each Animal
Animals are calmer with somebody they know. There are thirty visits, but only six animals.
> door pulsar : Rufus, again
So the name of the animal is the key. The same name always goes to the same nurse.
> pulsar vets : Rufus: same nurse : ok
How many animals met more than one nurse? None.
= vets : 1 nurse per animal : ok

# "I Cannot Do This One"
Two animals are treated and done. But the third is a dragon.
> pulsar vets : a dragon?
The vet says: I cannot do this one, and hands it back. It comes again. And again. Three times.
> vets pulsar : not me! : bad
> pulsar vets : dragon, again : amber
> vets pulsar : not me! : bad
= pulsar : handed back 3 times : bad

# A Case Nobody Can Solve
It could go round like that forever, and get in everybody's way.
= vets : stuck : bad
So after a few tries, Pulsar puts it aside, on the desk of the chief: a dragon with a cough. This place is called a dead letter topic.
> pulsar chief : dragon with a cough : amber
= vets : free again : ok

# A Reminder for Later
Minka needs a second pill, but later. The message is sent now.
> door pulsar : Minka, second pill
Pulsar waits with it. The phone is silent.
= pulsar : not yet... : amber
And at the right moment: Minka needs her second pill.
> pulsar vets : Minka's second pill : ok

# What to Remember ~
With Pulsar, the messages stay, and each group chooses how to share them: alone, all together, or by key.
> pulsar screen : alone, in order : ok
> pulsar vets : shared, or by key : ok
Inside, serving and storing are done by different servers. That can grow very far, but it is also more to look after.
= pulsar : powerful, more to run : amber
