title Spark Structured Streaming
sub A supermarket, and a table that keeps growing.
node tills 0 1 🧾 Tills
node folder 1 1 📁 Folder
node spark 2 1 ✨ Spark
node boss 3 0 👩‍💼 Manager
node mark 3 2 🔖 Checkpoint

# The Takings So Far ~
In a supermarket, every till drops a small file with its latest receipts into a folder.
> tills folder : receipts
> tills folder : receipts
The manager wants to know the takings so far. But who wants to count yesterday's files again?
> folder boss : all files, again? : bad
Spark sees the folder as one table, that keeps growing. You ask an ordinary question, and Spark keeps the answer up to date.
> folder spark : new rows
> spark boss : the takings so far : ok

# The First Files Arrive
Two tills send three receipts.
> tills folder : 3 receipts
> folder spark : 3 rows
Spark takes them as one small batch. Product one: fifty. Product two: ten.
> spark boss : product 1: 50 : ok
> spark boss : product 2: 10 : ok

# Only the New File
One more file arrives. Spark knows which ones it has already read. It wrote that down.
> tills folder : 1 more file
> mark spark : already read: 2 files
So it only reads two new rows, and adds them to the old answer.
> folder spark : 2 rows : ok
> spark mark : 3 files read : ok
> spark boss : product 2: now 15 : ok
> spark boss : product 3: 50 : ok

# Names Instead of Numbers
Product one, product two. That is not nice to read.
= boss : what is product 1? : amber
There is an ordinary table with the names. Spark joins it with the stream. Bread, fifty. Cheese, fifty. Milk, fifteen.
= spark : numbers and names
> spark boss : bread 50, cheese 50 : ok
> spark boss : milk 15 : ok

# The Till That Was Offline
Now by the hour. Nine o'clock: sixty. Ten o'clock: fifty five.
> spark boss : 9:00: 60 : ok
> spark boss : 10:00: 55 : ok
One till was offline. At twelve, it sends two old receipts. The rule is: up to half an hour late is fine.
> tills folder : 2 old receipts : amber
= spark : half an hour late is fine
Seven, from a quarter to twelve, still counts. The one from half past nine is too late. So nine o'clock stays at sixty.
> spark boss : 11:00: 7 : ok
x spark boss : 9:30: 999

# What to Remember ~
Ask an ordinary question about a growing table, and let Spark do the rest, batch by batch.
> folder spark : a small batch
> spark boss : a new answer : ok
So answers are usually seconds old. If each event must be handled at once, look at Flink. And never delete the checkpoint, while you still need the totals.
= mark : never delete me : amber
