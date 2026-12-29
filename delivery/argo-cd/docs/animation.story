title Argo CD
sub A theatre where the stage must always look like the drawing.
node designer 0 0 🎨 Designer
node git 0 2 📐 Drawings (git)
node argo 1 1 🧑‍🔧 Stagehand (Argo CD)
node stage 2 1 🎭 Stage (Kubernetes)
node visitor 2 2 🚶 Visitor

# The Drawing and the Stage
In a theatre, there is a drawing of the stage. A red chair, and a brown table. It is kept in git, where every change is written down.
> designer git : red chair, brown table
A stagehand called Argo C D looks at the drawing, and looks at the stage.
> git argo : red chair, brown table
> stage argo : empty : amber
They are not the same. So it builds what is missing.
> argo stage : chair and table : ok
= stage : red chair, brown table : ok

# A New Drawing
The designer wants a blue chair, and also a lamp. Nobody goes to the stage. Only the drawing changes.
> designer git : blue chair, and a lamp
> git argo : something is new : amber
> argo stage : blue chair, lamp : ok
= stage : blue chair, table, lamp : ok
So if you want to know what is on the stage, you can simply read the drawing.

# Somebody Paints the Chair
During the day, a visitor paints the chair green. It was well meant, but it is not in the drawing.
* visitor
> visitor stage : green paint : bad
> stage argo : the chair is green : bad
A moment later, the chair is blue again.
> argo stage : blue : ok
Then somebody takes the lamp away. And the lamp comes back too.
> visitor stage : takes the lamp : bad
> argo stage : a lamp : ok
This is called self healing.

# No Longer Needed
Now the designer removes the table from the drawing. The stagehand sees that it is still on the stage, and carries it away.
> designer git : no table
> git argo : no table
> argo stage : table away : amber
= stage : blue chair, lamp : ok
Without this, old things would stand around for years, and nobody would know why.

# Take It Back
But the director wants the table back. So the last change to the drawing is taken back.
> designer git : undo the last change
> git argo : with a table
> argo stage : a table : ok
Nothing was wiped out. The history shows the change, and also that it was undone.
= git : every change is kept : ok

# A Drawing That Cannot Be Built
Next, there is a mistake in the drawing. A sofa, with a name that Kubernetes does not accept.
> designer git : a sofa, with a bad name : bad
> argo stage : a sofa? : bad
> stage argo : not possible : bad
The stagehand says that the drawing and the stage are not the same. But everything that was there still stands.
= argo : not the same : bad
= stage : chair, table, lamp : ok

# What to Remember ~
Write down in git what should run. Let a program compare it with what really runs, all the time.
> git argo : how it should be
> stage argo : how it is
> argo stage : the difference : ok
Then changing something is a commit, and going back is a commit too.
> designer git : one commit : ok
