title REST
sub A boat rental, and an app that never sees its program from the inside.
node app 0 1 📱 App
node bob 0 2 🧔 Bob's app
node server 1 1 🛎️ Boat rental
node swan 2 0 🦢 /boats/1
node list 2 2 📋 /boats

# A New Boat
A boat rental has a new boat, the Swan. An app wants to add it. It sends the boat to the address of all boats, with the word POST. Post means: here is something new.
> app server : POST /boats
> server list : Swan, 4 seats
The answer is a number, and an address. Two hundred and one means created.
* swan
> server app : 201: it is /boats/1 : ok

# Every Boat Has an Address
From now on, this boat has its own address, just like a web page. The word GET means: show me.
> app server : GET /boats/1
> swan server : Swan, 4 seats
> server app : 200: Swan, 4 seats : ok
The app does not know how the server works inside. It only knows addresses, and a few words. That is REST.

# Say It Twice
The word PUT means: make it exactly like this. If a call gets lost, you can simply say it again. The boat is still the same boat.
> app server : PUT /boats/1: 5 seats
> app server : PUT /boats/1: 5 seats
> server swan : 5 seats : ok
But if you say POST twice, you get two boats.
> app server : POST Duck
> app server : POST Duck
= list : Duck, Duck : bad

# The Number Tells What Happened
Every answer begins with a number. Four hundred and four: there is no such boat.
> app server : GET /boats/99
> server app : 404: no such boat : amber
Four hundred: your boat makes no sense. Four hundred and five: that is not possible here.
> app server : POST a boat, 0 seats
> server app : 400: at least 1 seat : amber
> app server : DELETE /boats
> server app : 405: not possible here : amber
Numbers that begin with a four mean: the caller made a mistake. With a five, it was the server. And with a two, all is well.
= server : 2: well, 4: you, 5: me : ok

# Nothing New
The app asks for the Swan again and again. Sending the same thing each time is a waste. So every answer has a version.
> server app : Swan, version 3
Next time, the app says: I already have version three. The answer is three hundred and four: nothing new. And not a single letter of the boat is sent.
> app server : I have version 3
> server app : 304: nothing new : ok

# Two People, One Boat
Ann and Bob both look at version three. Ann saves her change first.
* bob
= app : Ann: version 3
= bob : version 3
> app server : change version 3
> server app : 200: saved : ok
Bob also wants to change version three. But that is no longer there. The server refuses, so he does not wipe out Ann's work.
> bob server : change version 3
> server bob : 412: too late : bad
Now he can look at the new version, and decide.

# Page by Page
The rental has many boats now. Nobody wants all of them in one answer. So the list comes in small pages.
> app server : GET /boats
> list server : 3 boats
> server app : 3 boats, and a next page : ok
Each answer says where the next page is, until there is no more.
> app server : the next page
> server app : 3 boats, and a next page : ok
> app server : the next page
> server app : 1 boat, and no more : ok

# What to Remember ~
Give every thing an address. Use the few words of the web: get, post, put, delete. And answer with an honest number.
> app server : GET /boats/1
> server app : 200 : ok
Then any program in the world can talk to you, and it does not need to know what is inside.
