title PgBouncer
sub A public workshop with few benches, many visitors, and a porter at the door.
node visitors 0 1 🧑‍🎨 100 visitors
node porter 1 1 💂 Porter (PgBouncer)
node benches 2 1 🪚 Benches (PostgreSQL)
node ida 0 0 👩 Ida
node max 0 2 👨 Max

# A Bench for Every Visitor
A public workshop has twenty benches. A hundred visitors come, and everybody wants a bench of their own.
> visitors benches : 100 visitors
= benches : 20 benches : amber
Twenty get one. Eighty are sent away.
> benches visitors : 80 sent away : bad
A database has the same problem. Each connection costs memory, so there is a limit.

# A Porter at the Door
But most visitors only stand around, and think. So there is a porter now. He gives you a bench when you really work, and takes it back at once.
* porter
> visitors porter : 100 come in : ok
> porter benches : 5 benches
All one hundred can come in, and everybody gets their work done. And there were never more than five benches in use.
> visitors porter : small jobs
> porter benches : one after the other : ok
= benches : 5 are enough : ok

# What You Leave on the Bench
There is one catch. Ida turns the lamp on her bench to number seven. Then she leaves.
* ida
> ida porter : a job
> porter benches : lamp to 7
Max gets the same bench, and wonders about the light. He never asked for that.
* max
> max porter : a job
> benches max : lamp is at 7 : bad
In a database, these are settings that belong to a connection.

# Only for This Job
So Ida says: only for this job. When she is done, the lamp goes back by itself.
> ida porter : 7, only for this job : ok
> porter benches : lamp at 7
> ida porter : done
= benches : lamp is normal again : ok
Now Max finds the bench as it should be.
> benches max : normal : ok

# Somebody Falls Asleep
Five visitors begin a job, and then fall asleep, in the middle of it. The porter cannot take their benches away.
> visitors porter : 5 begin a job
= benches : 5 busy: zzz : bad
The next visitor waits. After two seconds, the porter tells him honestly: there is no bench.
> max porter : a bench, please?
> porter max : none is free : amber
So keep your jobs short. Never wait for something else in the middle of one.

# Ask the Porter
The porter knows everything that happens at the door. You can simply ask him.
> visitors porter : how busy is it?
> porter visitors : 5 busy, 0 waiting : ok
If the waiting line grows all day long, you need more benches, or shorter jobs.

# What to Remember ~
Many programs can share a few connections, because most of the time, they do not need one.
> visitors porter : many
> porter benches : few : ok
But the bench is not yours. Leave nothing on it, and do not fall asleep.
= benches : short jobs, please : amber
