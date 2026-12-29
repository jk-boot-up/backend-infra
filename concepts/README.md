# Concepts

Ideas that several technologies share. Here they are built in plain Java, small enough to read in one sitting. The folder of each technology shows how that tool does it.

- [Load balancing](load-balancing/): Load balancing decides which of several equal servers answers the next request, so that nobody waits while a server has nothing to do.
- [Sharding](sharding/): Sharding divides one large set of data over several servers, so that each server holds only a part of it.
- [Replication](replication/): Replication keeps full copies of the same data on several servers, so that losing one server loses nothing.
- [Consistent hashing](consistent-hashing/): Consistent hashing gives every key a home on one of several servers, and moves only a few keys when a server comes or goes.
- [Consistency](consistency/): When the same data is kept in two places and the line between them breaks, you can have the right answer or an answer at once, but not both.
- [Leader election](leader-election/): Leader election lets a group of equal computers agree on one that decides, and choose a new one when it is gone, without ever having two that count.
- [Distributed locks](distributed-locks/): A distributed lock lets only one of several programs do something at a time, even though each of them runs on its own computer and may stop at any moment.
- [Transactions](transactions/): A transaction makes several changes happen together or not at all, and decides how much people who work at the same time may notice of each other.
- [Indexes](indexes/): An index is a sorted list next to a table that says where to look, so that a database reads three pages where it would have read all of them.
- [Caching patterns](caching-patterns/): Caching patterns are the few well-known ways to keep a fast copy next to slow data, and to keep the two in agreement.
- [Rate limiting](rate-limiting/): Rate limiting decides how often somebody may do something, so that a rush cannot break the thing everybody wants.
- [Backpressure](backpressure/): Backpressure lets a slow part of a system tell a fast one to slow down, so that nothing piles up in between until it breaks.
- [Idempotency](idempotency/): An idempotent request can be sent again and again, and still has its effect only once.
- [Outbox](outbox/): The outbox pattern saves a change and the message about it in one database transaction, so that neither can exist without the other.
- [Saga](saga/): A saga is a job in several steps at different places, where every step knows how to undo itself.
- [Dead letter queues](dead-letter-queues/): A dead letter queue is a table on the side for messages that cannot be handled, so that one bad message does not stop all the others and does not get lost either.
- [Event sourcing and CQRS](event-sourcing/): Event sourcing keeps everything that happened and works out the present from it. CQRS keeps separate views for reading, one for each question.
