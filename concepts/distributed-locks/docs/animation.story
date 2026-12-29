title Distributed Locks
sub One telescope on a mountain, and several astronomers in the same clear night.
node ada 0 0 👩‍🚀 Ada
node ben 0 2 👨‍🚀 Ben
node hook 1 1 🪝 Hook with the key
node telescope 2 1 🔭 Telescope
node cleo 2 2 🧑‍🚀 Cleo

# Nobody Asks
On a mountain stands one telescope. Ada turns it to Saturn. A moment later, Ben turns it to Mars.
> ada telescope : Saturn
> ben telescope : Mars : amber
Ada presses the button, and wonders why her Saturn is so red.
> telescope ada : a photo of Mars : bad

# One Key on the Hook
So they hang a key on a hook. Only the one who has the key may touch the telescope.
> hook ada : the key : ok
> ada telescope : Saturn : ok
> ben hook : the key, please
= hook : empty, please wait : amber
Ada gives it back, and now Ben can work.
> ada hook : the key
> hook ben : the key : ok
> ben telescope : Mars : ok

# The Key Is in the Snow
One night, Ada goes home, and loses the key in the snow. The hook stays empty. Ben waits a whole day, and nobody can work.
> hook ada : the key
! ada
= hook : empty for ever : bad
> ben hook : the key? : bad
So from now on, every key is valid for thirty minutes only. After that, a new one hangs on the hook, all by itself.
= hook : 30 minutes : ok
> hook ben : a new key : ok
Such a key with an end is called a lease.

# Ada Falls Asleep
That sounds perfect. But one night, Ada takes the key, and falls asleep. Her thirty minutes are over, and Ben gets a new key.
> hook ada : the key
= ada : asleep : amber
> hook ben : a new key
> ben telescope : Mars
Then Ada wakes up. She does not know that she was asleep. For her, it is still her turn.
> ada telescope : Jupiter : bad
> telescope ben : a photo of Jupiter : bad
This happens to programs too. They pause for a moment, and never notice it.

# A Number on Every Key
So every key gets a number, and each number is higher than the last. Ada has key one. Ben has key two.
> hook ada : key 1
> hook ben : key 2
Now the telescope itself pays attention. It has seen a two. So it no longer listens to a one.
> ben telescope : Mars, with key 2 : ok
= telescope : highest so far: 2 : ok
> ada telescope : Jupiter, with key 1 : amber
> telescope ada : too old : bad
> telescope ben : a photo of Mars : ok
That number is called a fencing token.

# Not Your Key
One more thing. Ada tidies up, and tells the hook that it is free. But Ben is still working! And already, Cleo gets a key.
> hook ben : a key
> ada hook : it is free now : bad
> hook cleo : a key : bad
+ ben telescope : Mars : bad
So the hook looks at the number first. Only the one who has the current key can give it back.
> ada hook : I give back key 1 : amber
= hook : not the current key : ok

# What to Remember ~
A lock for several computers needs an end, a number, and somebody who checks the number.
> hook ben : until when, and a number : ok
> ben telescope : checked : ok
And think first. If nothing bad happens when two do the same work, a simple key is good enough.
= hook : keep it simple : ok
