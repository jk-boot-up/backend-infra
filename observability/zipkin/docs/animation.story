title Zipkin
sub A parcel, three places, and the same number on every stamp.
node you 0 0 🙋 Customer
node counter 0 1.6 📮 Counter
node hall 1 1.6 🏭 Sorting hall
node van 2 1.6 🚚 Van
node zipkin 1 0 🔖 Zipkin

# Where Is It? ~
A parcel goes over the counter, through the sorting hall, and onto a van.
> you counter : a parcel
> counter hall : parcel
> hall van : parcel
Each place knows only its own part. If the parcel is late, who can tell the whole story?
= counter : I passed it on
= hall : me too
= van : it is late : bad
So each place puts a stamp on it. Zipkin collects the stamps, and puts them together.
> counter zipkin : stamp
+ hall zipkin : stamp
+ van zipkin : stamp

# The Same Number Everywhere
The counter gives the parcel a number.
> you counter : a parcel
= counter : number 81 : ok
The number travels with the parcel. The sorting hall sees the same one, and so does the van.
> counter hall : parcel, number 81
= hall : number 81 : ok
> hall van : parcel, number 81
= van : number 81 : ok

# The Parcel's Journey
Now the stamps arrive at Zipkin. Not always in the right order.
> van zipkin : stamp 81
+ counter zipkin : stamp 81
+ hall zipkin : stamp 81
But they share a number, so they become one journey. Five stamps, from three places, with one beginning.
= zipkin : 5 stamps, 1 journey : ok

# One in Ten
On a busy day, stamping everything is too much work. Fifty more parcels come.
> you counter : 50 parcels
So the counter marks only every tenth. The others follow that decision. Either the whole journey is recorded, or nothing.
> counter hall : 1 in 10 is marked
= zipkin : 5 journeys : ok

# The Van Breaks Down
Now a van has a flat tyre. The customer only sees an error.
> counter hall : parcel
> hall van : parcel
= van : flat tyre : bad
> counter you : error : bad
But in Zipkin, we find the journey that failed, and see where it stopped, and why.
> van zipkin : flat tyre : bad
= zipkin : it was the van : ok

# Who Works with Whom?
From all the stamps, Zipkin draws a map. The counter works with the sorting hall. The sorting hall works with the van.
> counter hall : 7 parcels, 1 failed
> hall van : 7 parcels, 1 failed
Nobody had to draw it by hand.
= zipkin : a map, for free : ok

# What to Remember ~
Every program puts a stamp on the request, and passes the number on.
> counter hall : number : ok
> hall van : number : ok
If one of them forgets the number, the journey is cut in two. For new projects, many teams record with OpenTelemetry, and it can send to Zipkin too.
= hall : never drop the number : amber
