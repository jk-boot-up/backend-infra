title Keycloak
sub A sports club with one reception desk for every door.
node nora 0 0 🏋️ Nora
node app 1 0 📱 Booking app
node desk 1 1.2 🛎️ Keycloak
node gym 2 0 🚪 Gym doors
node otto 0 2.4 😏 Otto
node robot 2 2.4 🤖 Cleaning robot

# Three Passwords? ~
A sports club has a booking app, a gym door, and a cleaning robot. Nobody wants a password for each.
* nora app gym robot
And the booking app should not even see a password. What it does not know, it cannot lose.
> nora app : my password? : bad
So there is one reception desk, for all of them. It checks who you are, and hands out a pass. That is Keycloak.
> nora desk : password : ok
> desk app : a pass : ok

# Logging In at the Desk
Nora opens the app. The app sends her to the reception desk.
> nora app : hello
> app desk : please check Nora
She types her password there, and only there. The app gets a code. It never saw the password.
> nora desk : password : ok
> desk app : a code
Then the app trades the code for a real pass.
> app desk : code and my own secret
> desk app : a pass : ok

# The Pass
What is on the pass? The name: Nora. Her roles: member, and trainer.
= app : nora: member, trainer : ok
And it is only valid for five minutes. If somebody steals it, it is soon worthless.
= desk : valid for 5 minutes : amber

# The Gym Door
The door reads the pass. It does not need to ask the desk each time.
> app gym : Nora's pass
Nora is a member. Open. And a trainer, so the trainers' room opens too.
= gym : open : ok
Otto is only a member. The trainers' room stays closed.
> otto gym : Otto's pass
= gym : closed, no trainer : bad

# A Forged Pass
Otto has an idea. He writes the word trainer onto his pass.
= otto : member, "trainer" : bad
> otto gym : changed pass : bad
But the pass carries a signature. After any change, it does not fit any more. The door sees: this is not real.
= gym : not real, closed : ok

# A Stolen Code
A thief copies the code, on its way to the app.
> otto desk : stolen code : bad
But the code alone is not enough. The app also has a secret of its own, and the thief does not know it. No pass.
x desk otto : a pass

# The Robot
The cleaning robot has no password, and no person sits behind it. It logs in with its own secret.
> robot desk : I am the robot
> desk robot : a pass : ok
Its pass opens the cleaners' cupboard. But not the gym, because a robot is not a member.
> robot gym : the cupboard : ok
x robot gym : the gym

# Guessing Passwords
Somebody guesses Otto's password. Once, twice, three times.
> otto desk : 1234? : bad
> otto desk : password? : bad
> otto desk : football? : bad
Now the desk locks the account for a while. Even the right password is refused, so guessing is no fun.
= desk : locked for a while : amber
x otto desk : the right one

# Good Night
Nora logs out. The app cannot get a new pass any more.
> nora desk : good night
x app desk : a new pass, please
But look: the old pass still opens the door, until its five minutes are over. The door only reads the pass. That is why it should be short.
> app gym : the old pass : amber
= gym : open, a few minutes more : amber

# What to Remember ~
One place checks who you are. Every program gets a pass, that it can check by itself.
> nora desk : who I am
> desk app : a pass : ok
> app gym : the pass : ok
Never build your own login, if you can avoid it. And when you check a pass, look at the signature, who made it, who it is for, and the time.
= gym : check all four : ok
