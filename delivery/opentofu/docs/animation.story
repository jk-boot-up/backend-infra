title OpenTofu
sub A summer camp that is built from a plan, and not from memory.
node leader 0 1 🧑‍🌾 Camp leader
node plan 1 0 📐 Plan
node tofu 1 1 🛠️ OpenTofu
node field 2 1 🏕️ Field
node notebook 1 2 📓 Notebook (state)
node sea 2 2 🏖️ By the sea

# A Plan on Paper
Every summer, a camp is built on a field. Three tents, and a kitchen. This time, the plan is written down.
> leader plan : 3 tents, 1 kitchen
First, OpenTofu only says what it would do. Add four things. Nothing has happened yet.
> plan tofu : 3 tents, 1 kitchen
> tofu leader : I would add 4 : amber
= field : empty

# Build It
That looks right. So build it.
> leader tofu : build it
> tofu field : 3 tents, 1 kitchen : ok
The kitchen comes after the tents, because it has to know how many plates it needs. Twelve.
= field : 3 tents, 12 plates : ok

# Nothing to Do
What happens if you run the same plan again? OpenTofu compares it with the field. Everything is there. Nothing to do.
> plan tofu : 3 tents, 1 kitchen
> field tofu : all there
> tofu leader : nothing to do : ok

# One More Tent
More children are coming, so ask for four tents. It adds one tent. And it builds the kitchen again, for more plates.
> leader plan : 4 tents
> tofu field : 1 more tent : ok
+ tofu field : a new kitchen : amber
Somebody asks for a hundred tents. The plan knows how big the field is, and says no.
> leader plan : 100 tents
> plan leader : the field is too small : bad

# The Storm
At night, a storm blows a tent away. Nobody has changed the plan, but the field is different now.
= field : a tent is missing : bad
OpenTofu looks at both, and sees the difference. It puts back only the one that is missing.
> field tofu : tent 2 is gone
> tofu field : tent 2 : ok
= field : 4 tents again : ok

# The Lost Notebook
How does it know which tents are its own? It keeps a notebook.
* notebook
> tofu notebook : tents 1 to 4, kitchen
If the notebook is lost, OpenTofu thinks that nothing was ever built. It wants to build everything once more.
- notebook
> tofu leader : I would add 5! : bad
So keep the notebook in a safe place, that the whole team can reach.
* notebook
> notebook tofu : tents 1 to 4, kitchen : ok
> tofu leader : nothing to do : ok

# A Second Camp
The same plan can build a second camp, by the sea, with only two tents. It gets its own page in the notebook.
* sea
> leader tofu : 2 tents, by the sea
> tofu sea : 2 tents, 1 kitchen : ok
And the first camp has not changed at all.
= field : as before : ok

# Pack Up
The summer is over. One command takes down everything that was built from this plan, and nothing else.
> leader tofu : pack up
> tofu field : take it all away : amber
= field : empty : ok
= sea : still there : ok
Next year, the plan is still there, and the camp stands again in a minute.

# What to Remember ~
Write down what you want, and not how to do it. The tool finds out what is missing.
> plan tofu : what I want
> field tofu : what is there
> tofu field : the difference : ok
Always read the plan before you say yes. And look after the notebook.
= notebook : keep it safe : amber
