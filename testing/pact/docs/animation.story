title Pact
sub A dance school, a tailor, and one sheet that both rely on.
node school 0 1 💃 Dance school
node standin 1 0 🎭 Stand-in
node paper 1 2 📜 Agreement
node tailor 2 1 🧵 Tailor

# Two Teams, One Sheet
A dance school orders costumes. The tailor's program sends a sheet, with the size, the colour, and the price.
> school tailor : Lea's costume?
> tailor school : size 122, red : ok
One day, the tailor tidies up. He thinks that height is a better word than size. All his own tests are green.
= tailor : height, not size : ok
> tailor school : height 122, red : amber
But the school looks for the word size, and finds nothing. It notices this on the day of the performance.
= school : size ??? : bad

# Write Down What You Need
So the school writes down what it needs. A size, which is a number. A colour, which is a word. The price it does not need, so it does not mention it.
> school paper : size and colour : ok
And it does not only write it. It tries its own program against a stand-in that answers exactly like this.
* standin
> paper standin : play this
> school standin : Lea's costume?
> standin school : size 128, blue : ok
= school : it works : ok
Only then, the agreement becomes a file. So nothing stands in it that the school does not really use.

# The Tailor Looks Into It
The file goes to the tailor. His real program gets every question that is in it, and the answers are compared.
> paper tailor : Lea's costume?
> tailor paper : size 122, red : ok
= paper : as agreed : ok
The school does not have to be there. The two teams never have to test together.

# What He May Change
What is he free to change? Another size, or another colour? Of course.
> tailor paper : size 140, green : ok
Something new on the sheet, such as buttons? No problem.
> tailor paper : and 6 buttons : ok
And the price may go. The agreement does not mention it, so nobody at the school reads it.
> tailor paper : no price : ok
= tailor : free to change : ok

# What He May Not Change
Now he tries it again. Height, not size.
> tailor paper : height 122 : bad
= paper : not as agreed : bad
Or the size as a word. Small.
> tailor paper : size: small : bad
= paper : not as agreed : bad
This time, he hears it at once, at his own desk, before anybody gets a wrong costume. Now he can call the school, and both decide.
> tailor school : may I change this? : ok

# What to Remember ~
The one who uses something writes down what is needed. The one who delivers checks it, before every change.
> school paper : what I need : ok
> paper tailor : still true? : ok
> tailor paper : yes : ok
So both can work at their own speed, and still fit together.
= school : own speed : ok
= tailor : own speed : ok
