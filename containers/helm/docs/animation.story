title Helm
sub A family with one recipe for many ice cream stands.
node family 0 1 👨‍👩‍👧 The family
node helm 1 1 📒 Helm, the recipe
node harbour 2 0 🍦 Harbour stand
node station 2 2 🍦 Station stand
node diary 1 2.3 🗓️ Diary

# One Stand Is Easy ~
A family opens an ice cream stand. On Kubernetes, that means a few files: for the menu, for the sellers, and for the address.
> family harbour : menu, sellers, address
Then they open a second one. They copy the files, and change the names by hand. One is forgotten.
> family station : copied files
= station : sells at the harbour?! : bad
So they write one recipe. Each stand only says what is different. That is Helm.
> family helm : one recipe : ok
> helm harbour : lemon : ok
+ helm station : chocolate : ok

# What Is in the Recipe?
Before they cook anything, they want to see what the recipe would do.
> family helm : show me first
It writes three things: a menu, the sellers, and an address. Nothing has been installed yet. That is a good habit, before you use a recipe from somebody else.
> helm family : 3 pieces : ok
= helm : menu, sellers, address : ok

# The First Stand
Now for real. Install the stand at the harbour. The flavour is lemon.
> family helm : harbour: lemon
> helm harbour : 3 pieces : ok
= harbour : lemon : ok

# Another Stand, the Same Recipe
A second stand, at the station. The same recipe, but with chocolate, and two sellers.
> family helm : station: chocolate, 2
> helm station : 3 pieces : ok
= station : chocolate, 2 sellers : ok
The harbour does not notice. It still sells lemon.
= harbour : lemon, 1 seller : ok

# A Flavour Nobody Knows
Somebody makes a mistake, and writes: sardine.
> family helm : harbour: sardine : bad
The recipe has a list of flavours that are allowed. So Helm refuses, before anything has changed.
> helm family : not in the recipe : bad
= harbour : still lemon : ok

# A New Flavour
The harbour should sell vanilla now. That is an upgrade.
> family helm : harbour: vanilla
> helm harbour : vanilla : ok
= harbour : vanilla : ok
And Helm writes it in its diary. Page one was lemon. Page two is vanilla.
> helm diary : page 2: vanilla : ok

# The Guests Want Lemon Back
But the guests are not happy. They want their lemon back.
= harbour : where is the lemon? : bad
Helm opens the diary at page one, and does what it says there. This is called a rollback.
> family helm : back to page 1
> helm harbour : lemon : ok
= harbour : lemon : ok
Going back is written down too. That is page three.
> helm diary : page 3: lemon again : ok

# Summer Is Over
Summer is over, and the station closes. Helm still knows every piece that belongs to it.
> family helm : close the station
> helm station : take away 3 pieces : amber
! station
Nothing is left behind. And the harbour is still open.
= harbour : still open : ok

# What to Remember ~
One recipe, a few choices, and a diary to go back.
> family helm : my choices : ok
> helm harbour : a whole stand : ok
> helm diary : a new page : ok
Read a recipe before you use it, because it can put anything into your cluster. And keep passwords out of the choices, because the diary remembers them.
= diary : no passwords, please : amber
