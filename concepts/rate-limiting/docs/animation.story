title Rate Limiting
sub A water slide, a hot day, and a guard at the stairs.
node children 0 1 🧒 Children
node guard 1 1 💂 Guard
node slide 2 1 🛝 Water slide
node list 1 0 📋 List of times
node basket 1 2 🛟 Swim rings
node stairs 2 2 🪜 Stairs

# Nobody at the Stairs
A water slide is safe for ten people a minute. It is hot, and thirty children arrive at once.
> children slide : 30 at once : bad
= slide : safe for 10! : bad
Nobody stops them. In a computer, that is a rush of requests, and the server breaks.
! slide

# Count to Ten Every Minute
So a guard stands at the stairs. He counts to ten, and starts again from zero at every full minute.
> children guard : 30 children
> guard slide : 10 : ok
> guard children : 20: later, please : amber
But some children are clever. Ten come at second fifty nine, and ten more at second sixty one. For the guard, that is a new minute.
> children guard : second 59
> guard slide : 10
> children guard : second 61
> guard slide : 10 more : bad
= slide : 20 in 2 seconds! : bad

# Look Back One Minute
Now the guard writes down the time of every slide. He always looks back exactly one minute from now.
* list
> guard list : times
> children guard : second 61
> list guard : 10 in the last minute
> guard children : not yet : amber
That is exact, and the trick no longer works. But he has to remember every single time. With millions of callers, that is a lot.
= list : 10 times for 10 slides : amber

# A Basket of Swim Rings
So he uses a basket with ten swim rings. Nobody slides without a ring, and every six seconds, one ring comes back.
* basket
> basket guard : 10 rings
> guard slide : 10 at once : ok
= basket : empty : amber
Twelve seconds later, two rings are back, and two children may slide.
= basket : 2 rings : ok
> guard slide : 2 : ok
After a quiet hour the basket is full, but never more than full. A short rush is fine, and the average stays right. This is called a token bucket.
= basket : 10, never more : ok

# Wait on the Stairs
Another way: the children wait on the stairs, and slide one by one, every six seconds.
* stairs
> children stairs : 8 children
> stairs slide : 1 every 6 seconds : ok
The slide sees a perfectly steady pace. But the stairs have an end. Two children do not fit, and are sent away.
= slide : steady : ok
> stairs children : 2: full : amber

# One Wild Visitor
Max loves the slide. He takes all ten rings, and there is none left for Ida.
> children guard : Max, 50 times
= basket : Max took all 10 : bad
> guard children : Ida: nothing : bad
So every child gets a small basket of their own. Max can use up his, but not hers.
= basket : 3 for each : ok
> guard children : Ida: 1 ring : ok

# Tell Them When to Come Back
If the guard only says no, a child asks again every second. That is six questions for nothing.
> children guard : now?
> guard children : no : bad
> children guard : now?
> guard children : no : bad
It is better to say: no, come back in six seconds. Then there is one more question, and the answer is yes.
> guard children : in 6 seconds : amber
> children guard : now?
> guard slide : yes : ok

# What to Remember ~
A rate limit protects what everybody wants to use. For most cases, the basket of rings is a good start.
> children guard : a request
> basket guard : a ring
> guard slide : ok : ok
Give each caller an own limit. And when you say no, say when to come back.
> guard children : in 6 seconds : amber
