title Mutual TLS
sub A pharmacy, a laboratory, and a line on which somebody is listening.
node pharmacy 0 1 💊 Pharmacy
node ear 1 1 👂 Man in the middle
node lab 2 1 🔬 Laboratory
node office 1 0 🏛️ Pass office
node stranger 2 2 🥸 Stranger
node flowers 0 2 💐 Flower shop

# Somebody Is Listening
A pharmacy asks a laboratory for the result of a blood test. Between them, there are many cables and boxes, and somebody sits at one of them.
> pharmacy ear : Mr Lind's result?
> ear lab : Mr Lind's result?
> lab ear : all fine
> ear pharmacy : all fine
The pharmacy gets its answer. And the man in the middle has read every word.
= ear : Mr Lind, all fine : bad

# A Secret Language
So both agree on a secret language, new for every conversation. This is called T L S.
> pharmacy ear : x7#q... : ok
> ear lab : x7#q... : ok
> lab ear : 9?kz... : ok
> ear pharmacy : 9?kz... : ok
The man in the middle still sees that they are talking. But he understands nothing.
= ear : I understand nothing : ok
= pharmacy : all fine : ok

# Is This Really the Laboratory
But a secret language does not help if you are talking to the wrong one. A stranger answers the phone, and says: laboratory, good morning.
> pharmacy stranger : who is there?
> stranger pharmacy : the laboratory : bad
So the laboratory has a pass, signed by an office that everybody trusts. It is called a certificate.
> office lab : a signed pass : ok
The stranger has a pass too, but he made it at home. The pharmacy does not know this signature, and hangs up.
> stranger pharmacy : a home-made pass : bad
= pharmacy : I hang up : ok

# And Who Are You
Now the pharmacy knows whom it is calling. But whom is the laboratory talking to? It could be anybody.
> flowers lab : Mr Lind's result? : amber
= lab : who are you? : amber
So the caller has to show a pass as well. Both sides show one. That is why it is called mutual.
> office pharmacy : a signed pass : ok
> pharmacy lab : my pass : ok
> lab pharmacy : my pass, and the result : ok
And without a pass, or with a home-made one, there is no conversation at all.
x flowers lab : no pass : bad

# A Real Pass Is Not Enough
The flower shop goes to the office, and gets a pass. A genuine one, with its own name on it.
> office flowers : a signed pass
> flowers lab : Mr Lind's result? : amber
The laboratory looks at the name. Yes, you really are the flower shop. And no, you may not see blood tests.
> lab flowers : not for you : ok
The pass says who somebody is. What they may do is another question, and you always have to ask it.

# The Pass Runs Out
Every pass has an end. One morning, the pharmacy calls with the pass of last month. The laboratory hangs up.
> pharmacy lab : last month's pass : amber
= lab : I hang up : bad
Nobody attacked anybody. Somebody only forgot to renew it. This is one of the most common reasons why big systems stand still.
> office pharmacy : a new pass : ok
> pharmacy lab : a new pass : ok
> lab pharmacy : the result : ok
So let a program renew them, long before they run out.

# What to Remember ~
Nobody can listen. I know who you are, and you know who I am.
> pharmacy lab : my pass : ok
> lab pharmacy : my pass : ok
Then look up what this one may do. And renew the passes in time.
= lab : a list of names : ok
> office lab : a new pass, in time : ok
