title WireMock
sub A sailing school, the tide, and somebody who plays the harbour office.
node teacher 0 1 ⛵ Sailing teacher
node program 1 1 📱 School's program
node standin 2 0 🎭 Stand-in (WireMock)
node office 2 2 ⚓ Real harbour office

# Somebody Plays the Office
A sailing school can only go out when the water is high. So its program asks the harbour office. But you cannot practise with the real one. It is closed at night, and it does not like test calls.
x program office : is it high? : bad
So somebody plays the office. We tell the stand-in: if anybody asks about Monday, say twenty past two.
* standin
= standin : Monday: 14:20
> program standin : Monday?
> standin program : 14:20 : ok
> program teacher : we sail at 14:20 : ok
The program does not notice any difference.

# What Did We Ask
The stand-in also remembers every question. So a test can look: did we ask exactly once? Did we say who we are?
> program standin : Monday? From Little Sail
= standin : 1 question, with a name : ok
That is useful, because some mistakes are not in the answer. They are in the question.

# A Question Nobody Practised
What about Sunday? Nobody prepared an answer for that. The stand-in does not guess. It says: I do not know this question, and writes it down.
> program standin : Sunday? : amber
> standin program : I do not know that : bad
= standin : an unknown question : amber
> program teacher : we stay in the harbour : amber

# A Bad Day on Purpose
Now comes the best part. The stand-in can be bad on purpose. It says: something is broken.
> standin program : an error : bad
Or it answers much too late. The program must not wait for ever.
= standin : much too late : amber
= program : I do not wait that long : ok
Or it hangs up in the middle. Or it talks nonsense, and says: high water is soon.
> standin program : hangs up : bad
> standin program : soon! : bad
Every time, the children stay in the harbour, and tie knots. That is the safe answer, and now we have seen that it works.
> program teacher : we tie knots : ok

# First No, Then Yes
Many troubles are short. So the stand-in says no to the first question, and yes to the second one.
> program standin : Saturday?
> standin program : busy : bad
> program standin : Saturday, please? : amber
> standin program : 11:45 : ok
> program teacher : we sail at 11:45 : ok
So we know that asking again really helps.

# The Stand-In Does Not Know the News
There is one danger. The real office gets a new form. The word is no longer high, but high water.
= office : a new form : amber
Our stand-in knows nothing about that. It still answers in the old way, and all our tests are green.
> standin program : 14:20 : ok
= program : all is well! : ok
But with the real office, nothing works.
> office program : high water: 14:20 : bad
A stand-in is only as good as what you told it. So compare it with the real one from time to time.

# What to Remember ~
Let somebody play the service that you cannot control. Then you can practise the bad days as well.
> program standin : a question
> standin program : a bad answer : amber
And never forget that it is only an actor.
= standin : only an actor : amber
