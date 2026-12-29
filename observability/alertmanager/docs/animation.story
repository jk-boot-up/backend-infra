title Alertmanager
sub A swimming pool full of sensors, and people who should keep listening.
node sensors 0 0 📟 Sensors
node pump 0 2 ⚙️ Pump
node desk 1 1 ☎️ Switchboard (Alertmanager)
node attendant 2 0 🧑‍🔧 Pool attendant
node doctor 2 2 👩‍⚕️ Emergency doctor
node marta 1 0 🧽 Marta

# One Call, Not Twelve
It is a cold morning. In the children's pool, twelve sensors notice that the water is too cold. All twelve ring.
> sensors desk : cold!
> sensors desk : cold! cold! : amber
> sensors desk : cold! cold! cold! : bad
The switchboard waits for a moment, and puts together what belongs together. Then it makes one call.
= desk : 12 alarms, 1 reason : ok
> desk attendant : children's pool, 12 sensors : ok
If the telephone rang twelve times, nobody would pick up any more. And that is dangerous.

# The Right Telephone
At the diving tower, somebody falls. This is not for the pool attendant. This is for the doctor, and at once.
> sensors desk : somebody fell! : bad
Every alarm carries a small label that says how serious it is. The switchboard reads it, and knows whom to call.
> desk doctor : diving tower! : ok
= attendant : not called : ok

# The Real Reason
In the cellar, the pump stops. Of course, the water gets cold after that.
> pump desk : I have stopped : bad
> desk attendant : the pump : ok
> sensors desk : cold! : amber
Should the attendant be called again, because of the water? No. He knows already, and he is running to the cellar. When the cause is known, its effects keep quiet.
= desk : because of the pump, quiet : ok
= attendant : one call only : ok

# We Know, Thank You
Today, Marta cleans the outdoor pool. The pump is off, on purpose.
* marta
> marta desk : outdoor pool, quiet for 1 hour : ok
> pump desk : I have stopped : amber
= desk : Marta knows : ok
Nobody is called. And this silence ends by itself. So nobody can forget to switch the alarm on again.
= attendant : 0 calls : ok

# It Is Over
The pump runs again. The attendant hears that too.
> pump desk : I am running : ok
> desk attendant : it is over : ok
So he does not go down to the cellar for nothing.
= attendant : back to my coffee : ok

# What to Remember ~
An alarm should mean: somebody has to do something, now.
> sensors desk : many alarms : amber
> desk attendant : one call : ok
Everything else only teaches people not to listen. So put together, sort, and leave out.
= attendant : I still listen : ok
