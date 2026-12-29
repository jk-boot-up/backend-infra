title Vault
sub A theatre where the keys used to hang on a nail.
node helper 0 0 🧑‍🔧 First helper
node second 0 2 👷 Second helper
node vault 1 1 🔐 Vault
node lights 2 0 💡 Stage lights
node db 2 1 🗃️ Ticket database
node book 2 2 📒 Notebook

# Keys on a Nail ~
A theatre has many doors, and many helpers. In the past, all the keys hung on a nail by the entrance.
* helper second lights db
Anybody could take any key. And nobody knew who had it.
= db : who was here? : bad
Now there is a key keeper. Everybody gets only their own keys, and everything is written down. For programs, that is Vault.
> helper vault : my key, please
> vault helper : only yours : ok
> vault book : written down : ok

# The Key Cupboard
The code for the stage lights is in the cupboard. It was changed once.
> helper vault : code for the lights?
> vault helper : second-code : ok
Vault also keeps the one before. If a change was a mistake, you can go back.
= vault : before that: first-code

# Only Your Own Door
Each helper has a list of doors. The stage lights are on it.
> helper vault : stage/lights
> vault helper : here it is : ok
The office safe is not. So the answer is no.
> helper vault : office/safe
= helper : refused : bad

# A Key That Melts
Both helpers need the ticket database. In the past, they shared one password, for years.
> helper vault : the database?
+ second vault : the database?
Now Vault makes a new user for each of them, on the spot. With different names.
> vault db : two new users
> vault helper : key 1 : ok
+ vault second : key 2 : ok
And each key melts after ten minutes. Nobody has to collect them.
= helper : gone in 10 minutes : amber
= second : gone in 10 minutes : amber
> helper db : key 1 : ok

# Take It Back
The first helper loses his key. Vault ends it, at once.
= helper : lost my key! : bad
> vault db : end key 1 : amber
x helper db : key 1
The second helper does not even notice. Her key was a different one, and it still opens.
> second db : key 2 : ok

# The Sealed Envelope
How do you hand over a secret, so that you know nobody has read it? In a sealed envelope, that opens only once.
> vault second : sealed envelope
= second : opened: second-code : ok
A second try fails. And if the envelope was already open when you got it, you know that something is wrong.
x helper vault : open it again

# The Secret Writing
The end of the play must stay secret. Vault turns the text into secret writing. The key for it never leaves Vault.
> helper vault : the end of the play
> vault helper : secret text, key 1 : ok
Later, the key is changed. The text is renewed, without anybody seeing it.
> vault helper : secret text, key 2 : ok
And it can still be read. The villain is the butler.
> helper vault : read it, please
> vault helper : the butler! : ok

# The Keeper's Notebook
Everything was written down. Also, that somebody tried the office safe.
> vault book : helper, office/safe, refused
= book : who, what, when : ok
But the codes themselves are not in the notebook. Otherwise, the notebook would be the best thing to steal.
= book : no codes in here : ok

# What to Remember ~
Give everybody only their own keys. Prefer keys that melt. And write down who took what.
> vault helper : short-lived key : ok
> vault book : who, what, when : ok
One question is always left: how does a program prove who it is, the very first time? Let it show something that its own platform gives it.
= helper : how do I prove it is me? : amber
