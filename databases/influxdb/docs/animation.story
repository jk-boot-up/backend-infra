title InfluxDB
sub A family that wants to know where its electricity goes.
node oven 0 0 🍞 Oven
node fridge 0 1 🧊 Fridge
node heat 0 2 🔥 Heating
node influx 1 1 📈 InfluxDB
node family 2 1 👨‍👩‍👧 The family
node sun 1 2.2 ☀️ Solar panels

# Where Does It Go? ~
A family gets a high electricity bill. Where does it all go?
* family
= family : so much?! : bad
Small meters on the oven, the fridge and the heating report every minute.
> oven influx : watts
+ fridge influx : watts
+ heat influx : watts
Every report is the same kind of thing: a value, a time, and a few labels. InfluxDB is built for exactly that.
= influx : value, time, labels : ok

# The Meters Start Sending
Nobody designs a table first. The three meters just start to send.
> oven influx : numbers
+ fridge influx : numbers
+ heat influx : numbers
Five hundred and forty measurements, and they are all stored.
= influx : 540 measurements : ok

# What a Point Looks Like
Here is one of them. Power, from the machine oven, in the room kitchen: two thousand watts. And at the end, the time.
> oven influx : oven, kitchen, 2000 watts
Machine and room are labels. They say where the number came from, and help you find it again.
= influx : labels: machine, room : ok

# Who Uses the Most
Who uses the most? The family asks for the average of each machine.
> family influx : average per machine?
The heating wins, with nine hundred watts. Then the oven. The fridge needs only one hundred.
= heat : 900 watts : bad
= oven : about 667 watts : amber
= fridge : 100 watts : ok
> influx family : it is the heating

# Hour by Hour
And when? InfluxDB cuts the time into hours, and adds up the whole house.
> family influx : hour by hour?
One thousand, then three thousand, then one thousand again. In the middle hour, the oven was on.
> influx family : 1000
> influx family : 3000 : bad
> influx family : 1000
= oven : it was me : amber

# A Meter Sends Twice
The fridge is not sure that its number arrived. So it sends it again. And again.
> fridge influx : same number
> fridge influx : same number
Same labels, same time. So it is the same point, and it is stored only once. Still five hundred and forty.
= influx : still 540 : ok

# A New Kind of Meter
In spring, the family puts solar panels on the roof. They also report the sunshine.
> sun influx : watts and sunshine : ok
That is a new kind of number. Nobody has to change a table. Older rows simply have none.
= influx : a new field, no work : ok

# What to Remember ~
InfluxDB is for measurements: a value, a time, and a few labels.
> oven influx : value, time, labels : ok
Labels are for things with few different values, like a room or a machine. For changes and connections between tables, keep an ordinary database next to it.
= influx : few different labels : amber
