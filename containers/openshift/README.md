# OpenShift

**OpenShift is Kubernetes with everything around it already chosen, connected and supported by Red Hat, and with stricter safety rules from the first day.**

This page has no program to run. OpenShift on one computer needs about 10.5 GB of free memory, and everything in this repository is made for a computer with 8 GB. What you learn in [Kubernetes](../kubernetes/) and [Helm](../helm/) works there too.

## The story

Think of an empty apartment and a hotel. Kubernetes is the apartment: solid walls, water and electricity, and you choose the furniture, the locks and the cleaning service yourself. OpenShift is the hotel: the rooms are ready, there is a reception desk, somebody repairs things, and there are house rules. You pay for that, and you cannot move the walls.

| You need | With plain Kubernetes | With OpenShift |
| --- | --- | --- |
| A door for visitors | choose and install an ingress or gateway controller | a router is included; you create a `Route` |
| A place for images | use a registry somewhere else | a registry can run inside the cluster |
| Building images | your own build system | builds in the cluster, even without a Dockerfile (Source-to-Image) |
| Logging in | connect your own login service | a login service is included |
| Seeing what happens | install monitoring yourself | Prometheus-based monitoring and a web console are included |
| Updates | you plan them for every part | the cluster updates itself, step by step, when you say so |
| Separate rooms for teams | a `Namespace` | a `Project`: a namespace with extra rules for who may ask for one |

## The surprise most people meet first

An image that works on Kubernetes may refuse to start on OpenShift. By default, OpenShift does not let a container run as root, and it even chooses a random user number for it.

So an image should:

- not need root, and not expect one particular user number
- write only into folders that belong to group `0` and that the group may write to
- listen on a port above 1024, such as 8080

These are good habits everywhere, not only on OpenShift.

## The words

- **`oc`**: the command line tool. It knows everything `kubectl` knows, and adds commands such as `oc new-project` and `oc login`.
- **Route**: an address that leads visitors from outside to a service.
- **Operator**: a program in the cluster that installs, updates and repairs another program. OpenShift itself is run by operators.
- **Security context constraints**: the house rules for what a container may do.
- **OKD**: the open-source project behind OpenShift, without the support contract.
- **MicroShift**: a very small version for devices with little memory.

## When does it make sense?

Choose OpenShift when a company runs many programs for many teams, wants one supplier to call when something breaks, or must keep everything in its own data centre. For learning, or for a handful of programs, plain Kubernetes, k3s or [Docker Compose](../docker-compose/) is less to pay for and less to look after.

If you have a computer with 16 GB of memory or more, OpenShift Local starts a complete one on your desk. See [its page at Red Hat](https://developers.redhat.com/products/openshift-local).
