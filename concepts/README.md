# Concepts

Ideas that several technologies share. Here they are built in plain Java, small enough to read in one sitting. The folder of each technology shows how that tool does it.

- [Sharding](sharding/): Sharding divides one large set of data over several servers, so that each server holds only a part of it.
- [Replication](replication/): Replication keeps full copies of the same data on several servers, so that losing one server loses nothing.
- [Consistent hashing](consistent-hashing/): Consistent hashing gives every key a home on one of several servers, and moves only a few keys when a server comes or goes.
- [Caching patterns](caching-patterns/): Caching patterns are the few well-known ways to keep a fast copy next to slow data, and to keep the two in agreement.
- [Rate limiting](rate-limiting/): Rate limiting decides how often somebody may do something, so that a rush cannot break the thing everybody wants.
- [Idempotency](idempotency/): An idempotent request can be sent again and again, and still has its effect only once.
- [Outbox](outbox/): The outbox pattern saves a change and the message about it in one database transaction, so that neither can exist without the other.
- [Saga](saga/): A saga is a job in several steps at different places, where every step knows how to undo itself.
