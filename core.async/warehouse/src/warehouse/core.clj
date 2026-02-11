(ns warehouse.core
  (:gen-class)
  (:require [clojure.core.async :as async
             :refer [>! <! >!! <!! go chan buffer close! alts!!
                     sliding-buffer dropping-buffer]]))

;; Function to drain a channel.
(defn drain-it [c]
  (go
    (println "Draining channel...")
    (loop []
      (when (<! c) ;; Take from channel. If not `nil`, recur
        (recur)))
    ;; Alternatively, using a `while` loop
    ;; (while (<! c)
    ;;   ;; Do nothing here!
    ;; )
    (println "Channel drained.")))

;; Close and clean-up channel
(defn clean-it [c]
  (close! c)
  (drain-it c))

;; Models a virtual warehouse.
;;
;; This example uses the code from the
;; [blog post by Brad Cypert](https://www.bradcypert.com/clojure-async/).

;; ## Channels

;; The maximum number of items (of any kind) we can store in our
;; virtual warehouse.

(def warehouse-capacity 10)

;; An implementation of our warehouse using a channel. Using a channel
;; allows us to acces our warehouse from multiple threads. This
;; approach models the ability of multiple, independent actors to
;; concurrently add or remove goods from our warehouse. When creating
;; our warehouse, we specify its capacity: the maximum number of
;; all items we can hold. When full, anyone wanting to **add** items
;; to our warehouse will need to wait until the warehouse is **not** full.

(def warehouse-channel (chan warehouse-capacity))

;; The following code will populate our warehouse with "items".
;;
;; We are a clothing warehouse. We can store:
;;
;; - `:socks`
;; - `:shoes`
;; - `:pants`
;; - `:shirt`s
;;
;; We will randomize the items we have in stock (initially), and then
;; we will begin adding and removing items.

;; ## Populating the Channel

;; This `stock-map` makes it easier to generate random stock by mapping
;; our stock items to integer values.
(def stock-map {0 :shirts
                1 :pants
                2 :socks
                3 :shoes})

(defn- generate-random-items []
  ;; `items` is a sequence of `warehouse-capacity` randomly generated
  ;; integers between 0 and 3 (`count (keys stock-map)`).
  (let [items (for [x (range warehouse-capacity)]
                (rand-int (count (keys stock-map))))]
    ;; This expression transforms the integral values in `items` into
    ;; the appropriate item in our `stock-map`.
    (map #(get stock-map %) items)))

;; We populate our warehouse
(defn load-items-into-channel [items channel]
  ;; The `>!!` is the **blocking put** operator. It attempts to put an
  ;; item onto the specified channel. If the channel is full, the thread
  ;; executing the put operation will **block** until after another thread
  ;; takes an item from the channel.
  ;; (let [put-dump-func (fn [item]
  ;;                       (println "Putting item" item "on channel")
  ;;                       (>!! channel item))]
  ;;   (map put-dump-func items))
  (map #(>!! channel %) items))

;; For debugging, one can fill our channel by a hard-coded call like
;; `(load-items-into-channel
;;    [:pants :socks :socks :shoes :shirt] warehouse-channel)`
;; in the REPL and then remove each item (one at a time) by executing
;; `(<!! warehouse-channel)` **five times**.
;;
;; As the author reports, if you attempt to remove more items than
;; are in the queue, you will block the REPL. Entering Ctrl-C will
;; terminate the blocking call. (Note: when running within a Doom
;; Emacs REPL, I needed to enter Ctrl-c **twice**.)

;; ## Parking versus Blocking

;; The alternative to a blocking take (`<!!`) is a "parking take",
;; `(<!)`. The author states, "Parking is available when you aren't
;; adding to and reading from channels on the main thread..." I'm
;; uncertain if this statement is true, but I do not have time to
;; investigate it currently.

;; To take advantage of parking while on other threads, we can use the
;; `go` macro. Within a `go` macro, one can freely use both parking
;; take, `<!` and parking put, `>!`. (A "parking put" will park the put
;; action allowing the thread to be used for other purposes and resuming
;; work when the put will succeed.)
;;
;; Remember, one can **only** use parking put and take (`>!` and `<!`)
;; inside a `go` block; however, you can also use blocking put and take
;; (`>!! and `<!!``) inside a `go` block.
;;

;; ## More on Go

;; A useful analogy to using a `go` block is waiting for something in
;; the mail. You can do many other things while you wait; once the mail
;; arrives, you retrieve what you've been waiting for and then continue
;; about your business.

;; Let's create another channel for payments. This channel allows us to
;; evaluate the "proposed payment" before actually removing an item from
;; the warehouse and giving that item to the user.
;;
;; This code creates the `payments` channel inside a function. This choice
;; allows us to create multiple payment channels at a later time.
;; Additionally, this function has the expected behavior for a payment:
;; check that the payment is actually "good". If payment is "good," take
;; an item from the warehouse. If the payment is "not good", print a
;; message indicating the problem.

;; (defn make-payment-channel []
;;   (let [payments (chan)]
;;     (go (while true
;;           (let [in (<! payments)]
;;             (if (number? in)
;;               (do (println (<!! warehouse-channel)))
;;               (println "We only accept numeric values! No number, no clothes!")))))
;;     payments))

;; ;; Let's test our code in the REPL.

;; ;; Drain our existing `warehouse-channel`...
;; (clean-it warehouse-channel)

;; ;; ...and re-initialize it.
;; (def warehouse-channel (chan warehouse-capacity))
;; (load-items-into-channel (generate-random-items) warehouse-channel)

;; (def incoming (make-payment-channel))

;; (>!! incoming 5) ;; Cheap pants - but we get them

;; (>!! incoming :foo) ;; We get nothin'

;; ;; Everything works great so far, but what if we take until the
;; ;; `warehouse-channel` is empty
;; ;;
;; ;; Let's repeatedly execute the expression `(<!! incoming 5)` nine (9)
;; ;; additional times.
;; ;;
;; (defn take-one []
;;   (>!! incoming 5))
;; (repeatedly 9 take-one)

;; ;; If we execute `take-one` again, the REPL will hang. (Remember the
;; ;; Ctrl-C trick.)
;; ;;
;; ;; But if we add (put) another item, `take-one` works just fine.

;; (>!! warehouse-channel :banana)
;; (take-one)

;; (clean-it warehouse-channel)
;; ;; (clean-it incoming)

;; ;; Notice that the executing the expression, `(take-one)`, printed
;; ;; the item taken from the warehouse, `:banana`. This behavior is
;; ;; actually built into the "take" behavior. Our thread attempted to
;; ;; put `:banana` into the warehouse and succeeded; however, until
;; ;; we actually executed `take-one` (which, in turn, invokes `>!!`),
;; ;; nothing was printed. When the take succeeded, it printed the
;; ;; item taken from our warehouse.

;; ;; Our current implementation, using `chan`, creates a "plain channel".
;; ;; Other possibilities are a:
;; ;;
;; ;; - `sliding-buffer` A channel using first-in, first-out semantics
;; ;;    (the created channel uses "queue" semantics but never blocks
;; ;;    because it is full)
;; ;; - `dropping-buffer` A channel using last-in, first-out semantics
;; ;;   (the created channel uses stack semantics but quietly discards
;; ;;   values added when the channel is full)
;; ;;
;; ;; Remember neither a `sliding-buffer` nor a `dropping-buffer` block
;; ;; when you attempt to add an item to a filled channel. These two
;; ;; channels silently discard items.

;; ;; ## Alts and Buffers

;; ;; Let's change our warehouse model. (In the "real world", the
;; ;; requirements never change, right?)
;; ;;
;; ;; We have demonstrated we can add fruit to the `warehouse-channel`;
;; ;; however, we really want don't want to mix fruit and clothing, but
;; ;; we want our warehouse to support both.
;; ;;
;; ;; When the user requests something from our warehouse (with payment!),
;; ;; we'll return the first item we get: perhaps cloting and perhaps
;; ;; fruit. (A more practical example would be uploading multiple images
;; ;; at once, but only displaying the **first** one that is available.)

;; ;; We'll define a `banana-channel`. Its capacity will only be three
;; ;; bananas and we will initialize it with one banana. But remember,
;; ;; _bananas rot_!. Consequently, our `banana-channel` will only hold
;; ;; three bananas. If a fourth banana arrives, we will "throw away" the
;; ;; oldest banana and add the newly arrived banana. This behavior only
;; ;; keeps the "freshest" bananas in our warehouse.
;; ;;
;; ;; And the easy way to accomplish this goal is to use a `sliding-buffer`.

;; (def banana-channel (chan (sliding-buffer 3)))

;; ;; Initialize our channel with one banana.
;; (>!! banana-channel :banana)

;; ;; Remember, a `sliding-buffer` uses "first-in, first-out" semantics.
;; ;; For example, if we added 0, 1, and 2 to a `sliding-buffer` in that
;; ;; order, the buffer would contain [2, 1, 0] (in that order). Adding
;; ;; 3 to that buffer would:
;; ;;
;; ;; - Drop the earliest item added, 0, to free space
;; ;; - Then add 3
;; ;;
;; ;; The resulting buffer would contain [3, 2, 1].

;; ;; Here's an example.

;; (def fifo (chan (sliding-buffer 3)))
;; (>!! fifo 0)
;; (>!! fifo 1)
;; (>!! fifo 2)

;; ;; Our channel is full, but we'll add another.
;; (>!! fifo 3)

;; ;; Let's now get everything from `fifo`
;; (println (<!! fifo))
;; (println (<!! fifo))
;; (println (<!! fifo))

;; ;; (clean-in fifo)

;; ;; Remember that a `dropping-buffer` has **different** (first-in,
;; ;; last-out) semantics. Adding 0, 1, and 2, in that order results
;; ;; in a buffer like [2, 1, 0]. However, attemptig to add 3 results
;; ;; in a buffer like [3, 1 0]

;; (def lifo (chan (dropping-buffer 3)))
;; (>!! lifo 0)
;; (>!! lifo 1)
;; (>!! lifo 2)

;; ;; Our channel is full, but we'll add another. Remember, because a
;; ;; `dropping-buffer` uses last-in, first-out semantics, evaluating
;; ;; the next expression will silently "drop" the 3.
;; (>!! lifo 3)

;; ;; Let's now get everything from `lifo`. The buffer still has the
;; ;; items [2, 1, 0].
;; (println (<!! lifo))
;; (println (<!! lifo))
;; (println (<!! lifo))

;; ;; (clean-it lifo)

;; ;; Back to our "banana-warehouse conundrum". Let's rewrite our function,
;; ;; `make-payment-channel` to use `alt!!`. The `alt!!` function, given a
;; ;; vector of channels, blocks the current thread until it can take an item
;; ;; from **any** of the channels in the vector. When an item is available,
;; ;; `alts!!` will take an item from the channel and return the vector,
;; ;; `[item channel-taken-from]`
;; ;;
;; ;; This behavior of `alt!!` allows us to take whatever item is first
;; ;; available. Sometimes, it will take from `warehouse-channel` (clothing);
;; ;; sometimes, it will take from `banana-channel`. In particular, if
;; ;; **one** of the two channels is **empty**, it will take an item from the
;; ;; other channel. Using `alt!!` will only block if **both** (all) channels
;; ;; are empty.

;; ;; Here's the modified `make-payment-channel` function.

;; (defn make-payment-channel []
;;   (let [payments (chan)]
;;     (go (while true
;;           (let [in (<! payments)]
;;             (if (number? in)
;;               (let [[item ch] (alts!! [warehouse-channel banana-channel])]
;;                 (println item "taken from" ch))
;;               (println "We only accept numeric values! No number, nada!")))))
;;     payments))

;; ;; To ensure correct operation, we'll recreate our two channels filling them
;; ;; appropriately.

;; (def warehouse-channel (chan warehouse-capacity))
;; (load-items-into-channel (generate-random-items) warehouse-channel)

;; (def banana-channel (chan (sliding-buffer 3)))
;; (>!! banana-channel :banana)

;; (def new-payments (make-payment-channel))

;; (>!! new-payments 5)
;; (>!! new-payments 5)
;; (>!! new-payments 5)

;; (clean-it warehouse-channel)
;; ;; (clean-it new-payments)
;; (clean-it banana-channel)

;; ;; Remember, making more than two payments might be necessary.


;; ;; ## Cleaning up with Close!

;; ;; Every warehouse needs to close at some point (even Amazon :))
;; ;; We can mimic closing our warehouse by closing our channels at any time
;; ;; using `close!`.
;; ;;
;; ;; The terming "close" may be a bit misleading. After invoking `close!`,
;; ;; one can **still** take any items remaining in the channel. Each take
;; ;; invocation will remove an item. When the channel has no items, calling
;; ;; take (either blocking or parking) will return `nil`.
;; ;;
;; ;; This behavior leads to a caution. If you put `nil` on a channel, you
;; ;; can no longer simply distinguish between a with no items channel and
;; ;; a channel with items that **may be** `nil`.
;; ;;
;; ;; Additionally, after closing a channel you can no longer put items.
;; ;; Invoking either `>!!` or `>!` will return `false`. (Previously calls
;; ;; to either `>!!` or `>!` always returned `true` - and we (at least, I)
;; ;; ignored this returned value.)
;; ;;
;; ;; Beware of the behavior of `close!`. Invoking `close!` **does not**
;; ;; empty a channel; it only prevents further puts and only successfull
;; ;; allows enough takes to empty the items in the channel when it was
;; ;; closed.

;; ;; Create a channel, add a single item and close it.
;; (def banana-channel (chan (sliding-buffer 3)))
;; (>!! banana-channel :banana)
;; (close! banana-channel)

;; ;; Even though the channel is closed, items in the channel are **still**
;; ;; available to be removed.
;; (<!! banana-channel)

;; ;; But if you try to remove too many, the executing thread will block
;; ;; (because of the blocking take (`<!!`) operation).
;; ;; (<!! banana-channel)

;; ;; And, once a channel is closed, any attempts to **put** items into the
;; ;; channel will return `false` (fail).
;; (>!! banana-channel :banana)

;; ;; Try to clean up.
;; (clean-it warehouse-channel)
;; ;; (clean-it incoming)
;; (clean-it banana-channel)

(defn -main [& args]
  println "Do nothing so far...")
