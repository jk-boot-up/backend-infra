# Problem Statement

## The scenario

Maya's online shop sells kettles, mugs and lamps. Today is the big sale. Every page asks the database for the same few prices, many shoppers want the same few items, and the shop may not lose an order or close when a machine breaks.

## The naive version

Ask the database every time, check the stock and then take from it, tell the packers once and hope, and run everything on one machine. Each of these works on a quiet day, and each fails on a busy one.

## What this project must deliver

- A product page that asks the database once and never keeps showing an old price.
- Baskets, recently viewed products, visitor counts and best sellers, each in the shape that suits it.
- A sale that never sells more than there is, with 100 shoppers at once.
- Orders that are not lost when nobody is listening or a packer's computer stops.
- Proof, against real servers, of what happens when memory is full, the power goes, a server dies, and one server is too small.
