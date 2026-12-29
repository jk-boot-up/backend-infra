title Weaviate
sub A help page that understands meaning, and also error codes.
node you 0 1 📱 Customers
node wea 1 1 🧭 Weaviate
node start 2 0 📄 Does not start
node signal 2 1 📄 No signal
node battery 2 2 📄 Battery empties

# Help! ~
A phone company has a help page. One customer writes: my screen is black.
> you wea : my screen is black
But the right article is called: phone does not start. Not one word is the same.
= start : no word in common : bad
Another types an error code: E forty two. There, only the exact word helps. Weaviate can search by meaning, and by words, at the same time.
> you wea : E42
= wea : meaning and words : ok

# Articles with a Meaning
There are four articles. Each has three numbers for its meaning: power, network, and billing.
= start : power
= signal : network
= battery : power
Articles about the same thing are close together, whatever words they use.
> start wea : meaning
+ signal wea : meaning
+ battery wea : meaning

# "My Screen Is Black"
My screen is black. By exact words, nothing is found.
> you wea : my screen is black
> wea you : by words: nothing : bad
By meaning, it is about power. So the right article appears.
> start wea : close in meaning : ok
> wea you : Phone does not start : ok

# "E42"
E forty two has no meaning that a model could feel. It is just a code.
> you wea : E42
But the word is in one article, exactly like that. No signal.
> signal wea : contains E42 : ok
> wea you : No signal : ok

# Both Together
Now a customer writes both: my phone is dead, it says E forty two.
> you wea : phone is dead, E42
There is a dial. Turned to words, the answer is: no signal.
= wea : dial: words
> signal wea : first : ok
Turned to meaning, it is: phone does not start. You decide how much each should count.
= wea : dial: meaning
> start wea : first : ok

# Only for New Phones
Something about power, but only for new phones.
> you wea : power, since 2024
x start wea : for old phones
Meaning, and an ordinary condition, in one question. Battery empties fast.
> battery wea : for new phones : ok
> wea you : Battery empties fast : ok

# Two Companies, One Server
Two companies share one server. Red, and blue. Each has its own closed room, called a tenant.
= start : Red's secret plan
= battery : Blue's price list
Red asks for everything, and sees only its own plan.
> you wea : red: everything?
> start wea : Red's plan : ok
Blue asks for everything, and sees only its own list.
> you wea : blue: everything?
> battery wea : Blue's list : ok

# What to Remember ~
Meaning helps, when people use other words. Exact words help with names and codes. Often, you want both.
> start wea : by meaning : ok
> signal wea : by words : ok
> wea you : the best of both : ok
Here, the meaning was written by hand, so you can see how it works. In real use, a model makes those numbers.
= wea : a model makes the numbers : ok
