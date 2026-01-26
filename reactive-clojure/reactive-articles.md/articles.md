# Articles on Reactive Programming

## Reactive Programming

- [Reactive Programming](https://medium.com/@bella.lafrenais/reactive-programming-b19b47cda8e6)


## Reactive and Event-Driven

- [Reactive vs. Event-Driven Programming Pros and Cons](https://aditya-sunjava.medium.com/reactive-vs-event-driven-programming-weighing-the-pros-and-cons-f2fd6abae52a)
- [Okay...But What Exactly is Reactive Programming - Part 1](https://levelup.gitconnected.com/okay-but-what-exactly-is-reactive-programming-64ca2aabd1aa)

## Key difference

Event-driven code

- The pattern

  "B is handling the data that A has produced one-by-one. Once B has 
  handled the data/event, it polls or waits on A for the next bit."

  A corollary: "B is interested in A, and B is controlling when the 
  next lot of data is **pulled** from A."
  
- Key concept **Listener**

- Key ideas

  - Created "complete" by default
  - `add...` by all consumers to detect additions
  - No built-in error handling

Reactive code

- The pattern

  "Observable A does something of interest, and sends that data to 
  Subscriber B."
  
  A corollary: "A is interesting to B, and A is controlling when the 
  next lot of data is **pushed** to B."

- Key concept **Subscriber**

- Three "key" methods for each `Observable`

  - `onNext(T value)`
  - `onError(Throwable error)`
  - `onCompleted()`
  
  The other key method is `subscribe()`

