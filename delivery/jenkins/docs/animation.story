title Jenkins
sub A village newspaper that is made the same way every single night.
node writer 0 1 ✍️ Writer
node jenkins 1 1 🤵 Jenkins
node readers 2 0 🔍 Readers
node press 2 1 🖨️ Printing press
node bike 2 2 🚲 Delivery
node editor 0 2 👩‍💼 Editor
node shelf 1 0 🗄️ Shelf

# The Same Steps Every Night
A village has its own newspaper. Every night, it must be written, checked, printed, and delivered. When tired people do it by hand, something is forgotten.
> writer jenkins : the mayor plants a tree
So the steps are written down in a file, and Jenkins goes through them, one after the other.
= jenkins : page written : ok
> jenkins readers : check it
> readers jenkins : fine : ok
> jenkins press : print it : ok
Every step is called a stage, and the whole list is called a pipeline.

# Two Readers at Once
There are two checks. One reader looks at the spelling, the other one at the length. They do not need each other.
> jenkins readers : spelling?
+ jenkins readers : length?
So they work at the same time, and the night becomes shorter.
> readers jenkins : both fine : ok

# Ask the Editor
The paper is printed. But before it goes out, a person should say yes.
> jenkins editor : may it go out? : amber
= bike : waiting
Jenkins waits. For a minute, or until tomorrow. Then the editor presses a button.
> editor jenkins : yes : ok
> jenkins bike : deliver it : ok
= bike : on its way : ok

# A Secret Stays Secret
The bicycles are in a garage, and the garage has a secret code. Jenkins knows it, and uses it.
> jenkins bike : opens the garage
Jenkins writes down everything it does. But in this diary, there are only four little stars.
= jenkins : code: **** : ok
So never write a secret into the list of steps. Give it to Jenkins to keep.

# A Spelling Mistake
On Tuesday, there is a storm, and a spelling mistake.
> writer jenkins : storm over teh village
> jenkins readers : check it
> readers jenkins : a mistake! : bad
Jenkins stops right there. Nothing is printed, and nothing is delivered. The mistake never reaches a reader.
= press : not printed : amber
= bike : not delivered : amber
= jenkins : failed : bad

# Always Tidy Up
What about the desk? It must be clean, after a good night, and also after a bad one. So there is a step that always runs.
= jenkins : the desk is clean : ok
And another one that only runs when something went wrong. Somebody calls the editor.
> jenkins editor : something is wrong : bad

# The Old Papers
Every paper that was printed is also kept on a shelf.
* shelf
> press shelf : a copy : ok
Weeks later, you can still look at Monday's paper. Exactly the one that was delivered.
> shelf editor : Monday's paper : ok

# What to Remember ~
Write your steps down once, and let a machine go through them, every time in the same way.
> writer jenkins : a change
> jenkins readers : check : ok
> jenkins press : make : ok
> jenkins bike : deliver : ok
A mistake stops the line early. That is cheaper than a mistake that has already been delivered.
