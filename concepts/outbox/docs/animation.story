title Outbox
sub An animal shelter, a vet, and a power cut at the worst moment.
node shelter 0 1 🐾 Animal shelter
node book 1 0 📕 Adoption book
node tray 1 2 📥 Tray (outbox)
node courier 2 2 🚴 Courier
node vet 2 0 🩺 Vet

# Book First, Then the Letter
Bella the dog has found a home. The shelter must do two things: write it in the book, and send a letter to the vet.
> shelter book : Bella adopted
Then the power fails, right between the two. The letter was never sent.
! shelter
x shelter vet : letter
= book : Bella: adopted : ok
= vet : knows nothing : bad

# Letter First, Then the Book
Then do it the other way round? First the letter, then the book.
> shelter vet : Bella has a home
And again, the power fails in between. Now the vet has a letter about an adoption that never happened.
! shelter
= vet : Bella has a home : bad
= book : nothing : bad
Two places can never be changed in one single step. That is the heart of the problem.

# A Tray Next to the Book
So the shelter puts a tray next to the book. Both belong to the same database. The adoption and the letter go in together, in one step.
* tray
> shelter book : Bella adopted
+ shelter tray : letter
If the power fails halfway, neither of them is there.
= book : nothing
= tray : nothing
So they do it once more. Now both are there. There is never just one.
> shelter book : Bella adopted : ok
+ shelter tray : letter : ok
= book : Bella : ok
= tray : 1 letter : ok

# The Courier Comes
A courier looks into the tray, again and again. He carries every letter to the vet, the oldest first, and ticks it off.
= tray : 3 letters
> tray courier : 3 letters
> courier vet : Bella, Rocky, Luna : ok
> courier tray : ticked off : ok
If he is late, or the vet is closed, nothing is lost. The letters wait in the tray.
= tray : nothing waiting : ok

# The Courier Falls
Oscar the cat is adopted. The courier delivers the letter, and falls off his bicycle, before he can tick it off.
> tray courier : Oscar
> courier vet : Oscar
! courier
The letter is still in the tray, without a tick. So the next courier carries it again. The vet makes two appointments.
^ courier
> tray courier : Oscar, again
> courier vet : Oscar, again : bad
= vet : Oscar, twice : bad
Never lost, but sometimes twice. That is the deal.

# The Vet Checks the Number
So every letter has a number, and the vet keeps a list of the numbers she has seen.
> courier vet : letter 1: Oscar
= vet : 1: done : ok
The same number comes again. She smiles, and throws it away.
> courier vet : letter 1: Oscar
= vet : 1 appointment : ok

# Keeping the Tray Small
After fifty kittens, the tray is full of old letters. Everything with a tick can go. What is still waiting, stays.
= tray : 51 old, 1 waiting : amber
> tray shelter : 51 thrown away
= tray : 1 waiting : ok

# What to Remember ~
Save the change and the message together, in one step, in one database. Then send the message afterwards, as often as needed.
> shelter book : change : ok
+ shelter tray : message : ok
> tray courier : later
> courier vet : maybe twice : amber
It arrives a little later, and perhaps twice. But it is never forgotten.
