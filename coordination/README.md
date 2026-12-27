# Coordination

Small, important facts that a group of programs must agree on.

- [ZooKeeper](zookeeper/): ZooKeeper keeps a few small, important facts that a group of programs must agree on: who is here, who is in charge, and whose turn it is.
- [etcd](etcd/): etcd is a small notebook that several computers keep together. Every line has a history, and everyone is told when a line changes. Kubernetes keeps its whole memory in it.
- [Consul](consul/): Consul is a phone book for programs: it knows where each one is and leaves out those that are not well.
