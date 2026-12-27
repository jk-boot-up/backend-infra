# Redis, Explained

## The idea in one sentence

Redis is a shared notepad in fast memory: programs store values under names, choose a shape that fits the job, and rely on each command being done completely before the next one starts.

## The story

### A Note by the Till

A Redis note has a name, called the key, and a value. `SET price:kettle 25` writes it, `GET price:kettle` reads it back, and `DEL price:kettle` removes it. Asking for a name that is not there gives nil, which means "nothing".
The colon has no special meaning to Redis. It is a naming habit: what it is, then which one.

### Look at the Notes First

Without Redis, every visit to the kettle page asks the database: five visits, five trips. With Redis, the page looks at its notes first. The first visit finds nothing, a miss, so it asks the database and keeps a copy. The next four
visits find the copy, a hit. Five visits, one trip. Keeping a copy close and using it again is called caching, and this way of doing it is called cache-aside.

### The Price Changes

The shop lowers the kettle to 20 in the database, but the page still shows 25, because the copy did not change. The fix is to change the database first and then delete the copy, so the next visit fetches a fresh one. As a safety net each copy
also gets a time limit, here 60 seconds, called its time to live. When it runs out, Redis removes the copy by itself.

### Ana Goes Shopping

A value does not have to be a single piece of text. Ana's basket is a hash: one name with small fields inside, kettle = 1 and mug = 2. Adding one more mug changes only that field, to 3. Her recently viewed products are a list: each
new product goes to the front, and the list is cut to three, so the lamp falls off the end and teapot, mug, kettle remain.

### The Front Page

Maya wants two things on the front page. How many different people came today is a job for a set, which keeps each name once: five visits, three visitors. The best sellers are a sorted set: every product has a score, and Redis keeps them
in order. At first the mug leads with 5. Four more kettles are sold, the kettle reaches 7, and it moves to the top without anyone sorting anything.

### The Last Lamp

One lamp is left. Ana and Ben both look and both see 1. Both buy, and both write back 0. One lamp has been sold twice. This is called a race condition: the result depends on who gets in between. The fix is to look and take in one step. `DECR`
takes one away and says what is left. Redis carries out one command at a time, so Ana gets 0 and has the lamp, and Ben gets -1, which means sorry, sold out.

### The Sale Opens

At noon 100 shoppers want 10 kettles. If each request first checks and then takes, all 100 see enough, and 100 are sold: the stock ends at -90. `DECR` alone would stop at the right moment, but the shop also wants rules, such as "three mugs or none". A short script,
written in a language called Lua, holds the whole decision: how many are left, stop if there are too few, otherwise take them. Redis runs the script as one step. Exactly 10 are sold, 90 are refused, and none are left. Redis transactions, `MULTI` and `EXEC`, also run several commands as one step, but cannot decide in the middle.

### Fewer Trips

The sale page shows 100 products. Asked one by one, that is 100 questions, each waiting for its answer: Redis itself counts 100 messages received. A pipeline puts all the questions in one envelope and reads all the answers together: 1 message. Redis does the same
work, but the travelling is gone. A pipeline does not make the commands atomic. Other shoppers' commands may run in between.

### Telling the Packers

Orders must reach the packing room. Publish and subscribe is a loudspeaker: order 101 is heard by the packer who is listening, but order 102, sent during lunch, is heard by nobody and is gone. A stream is a line of orders that stays. Orders 201 and 202 wait until someone comes.
A group of packers shares the line, and each order goes to one of them. Sam takes 201 and his computer stops before he says it is finished, so Redis still lists it as unfinished, and Rita takes it over. Because an order can be handed out again, packing must be safe to repeat: check
whether it was already sent.

### Everyone Asks at Once

The kettle's copy runs out at the busiest moment. Fifty shoppers find nothing at the same time, and all fifty ask the database: a cache stampede. The fix is a lock, which is just another note: `SET lock:kettle ... NX PX 10000` means write it only if it is not there, and remove it after ten seconds.
One shopper gets the lock and makes the trip. The others wait a moment and look again. One trip, fifty answers. The time limit is there in case the owner of the lock crashes, and each owner writes a private word in the lock so that it only ever removes its own.

### The Notepad Is Full

Memory is limited, and the shop sets a maximum. When it is reached, a rule decides what happens. With `noeviction`, nothing is thrown away and new data is refused with an out-of-memory error. With `allkeys-lru`, Redis drops the notes that have not been used for the longest time. Photo 1, which people keep looking at, stays.
Redis picks from a sample rather than comparing every note, so the choice is very good but not perfect. For a pure cache, `allkeys-lru` is a sensible start. For data that must not vanish, `noeviction` is.

### The Power Goes Out

Memory forgets when the power goes. Ana's basket, kept in memory only, is empty after a crash. With the append-only file, Redis also writes every change to disk, like a diary, and reads it back when it starts: the basket still holds 3 mugs. This project writes to disk on every change. The usual setting writes once a
second, which is much faster and can lose about the last second. The other way is a snapshot, a photograph of everything taken now and then: small and quick to load, but whatever changed after the last photograph is lost. Many installations use both.

### A Second Server

A diary helps after a restart, but the shop is closed until then, and a broken machine may not come back at all. So a second server follows the first and copies every change. It is called a replica. It can answer reads, but refuses writes. When the main server dies, the replica still knows the price, and once promoted it accepts writes.
In this project it is promoted by hand. In real life Redis Sentinel, a small group of watchers, agrees that the main server is gone and promotes a replica. The replica is always slightly behind, so the last few changes can be lost.

### The Shop Outgrows One Server

Every copy holds everything, so copies do not make more room. To hold more, the data itself is divided, which is called sharding. Redis Cluster has 16384 numbered slots, shared between its servers. A checksum of the key, divided by 16384, leaves a remainder, and that is the slot: price:kettle is 4885, on the first server, and price:lamp is 8727, on the second.
Ask the wrong server and it answers MOVED with the right address; real clients remember the map and go straight there. Commands that touch several keys need them in one slot, so only the part in braces is counted: basket:{ana} and recent:{ana} are both in slot 14585. In a real cluster every server also has its own replica.

## The verdict

Start small: a copy of what is read often, with a time limit, deleted when the original changes. Add the rest when the shop needs it. Decide what may be lost before choosing persistence and replicas, set a memory limit and a rule for a full memory, and keep Redis on a private network with a password.

## How to recognise this in code you did not write

- `GET`, then a database call, then `SET` with an expiry: a cache.
- `SET key value NX PX ...`: a lock.
- `eval` with a short script: a decision that must not be interrupted.
- Keys with `{braces}`: data that must stay together in a cluster.

## Where you have already met this

- Shopping sites that remember a basket between visits.
- Game leaderboards and "most popular" lists.
- Websites that say "too many attempts, try again in a minute".
- Staying signed in while moving between a site's many servers.
