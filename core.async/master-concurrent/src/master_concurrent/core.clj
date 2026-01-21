;; The code in this tutorial is from the chapter,
;; "Master Concurrent Processes with core.async" of the book,
;; _Clojure for the Brave and True_.
;;
;; This code focuses on a general introduction to concurrent
;; processing in Clojure. For code focusing on using `core.async`
;; from ClojureScript, consider reading the chapter,
;; "Lesson 25: Intro to Core Async" in the book, _Learn ClojureScript_.
;; The material in this chapter is not as in depth as the material
;; in _Clojure for the Brave and True_; however, I think that briefer
;; coverage may result from limitations on the use of `core.async`
;; in ClojureScript itself (limited by the single threading nature
;; of JavaScript).
;;
;; A couple of other tutorial style references that introduce
;; `core.async`:
;;
;; - [The Clojure core.async walkthrough](https://github.com/clojure/core.async/blob/master/examples/walkthrough.clj)
;; - [Introduction to Asychronous Programming in Clojure](https://www.bradcypert.com/clojure-async/)
;;
;; The second article tries to use "more realistic" data and may be more helpful.
;;
;; Finally, the article [Go Block Best Practices](https://clojure.org/guides/core_async_go)
;; provides advice on how to effectively use go blocks.

(ns master-concurrent.core
  (:require [clojure.core.async
             ;; The official walkthrough uses `:as async` (my preference)
             :as a
             :refer [>! <! >!! <!! go chan buffer close! thread
                     alts! alts!! timeout]]))

;; ## Getting started

;; A process that simply prints the message it receives.
;;
;; A process is an independent thread of control; however,
;; the details are hidden.

;; Creates a channel. A channel is a mechanism to communicate between
;; two processes (not operating system processes but threads of
;; control). One uses a channel to communicate messages. A message
;; is any Clojure value.
(def echo-chan (chan))

;; A "process" that prints any message sent to the channel, `chan`.
;;
;; A `go` block executes its "block" on a thread pool containing a
;; number of threads equal to the number of cores on your machine
;; _plus two_.
(go (println (<! echo-chan)))

;; Now send a message from the main thread (the REPL) to this newly
;; created process. Note that the "process" prints the text, but
;; evaluating this expression returns `true`.
(>!! echo-chan "ketchup")

;; I tried sending "mustard" to the channel and everything seemed
;; to "choke". I'm uncertain why. I believe the channel is still
;; open but I think the `go` statement has finished; consequently,
;; no "process" exists to take anything from the channel. I even tried
;; recreating the go block and then sending the second message;
;; everything appears to work but the second go block never seems
;; to print anything. I obviously have much to learn.
;; (go (println (<! echo-channel)))
;; (>!! echo-chan "mustard")

;; Remember, when you **put** a message on a channel the process
;; executing the "put" (`<!`) will **block** until another process
;; arrives to "take" (`>!!`) the value put onto the channel.
;; Consequently, at least for channels with a default size, 1, two
;; processes "synchronize": a process executing a "put" will await
;; a process executing a "take". If nothing is in the channel, a
;; process executing a "take" will **wait** until another process
;; puts a value on the channel.

;; Ha ha! The author warns later, "...if you do the following,
;; your REPL will block indefinitely"
;; `(>!! (chan) "mustard")`
;;
;; This expression creates a new channel (inaccessible to any
;; other code) and then waits for **another** process to put
;; something on the channel.

;; ## Buffering

;; One can create a buffered channel
;;
;; The following channel contains **two** slots for items. A
;; process putting an item on the channel when created will
;; **not** wait because the channel contains two slots.

(def echo-buffer (chan 2))

;; The first put operation **will not** wait.
(>!! echo-buffer "ketchup")

;; Nor will the second operation
(>!! echo-buffer "mustard")

;; However, the third **will** wait because the channel has no free
;; slots. I have commented this out because it will prevent me from
;; restarting my REPL in emacs (or leiningen).
;; (>!! echo-buffer "pickles")

;; One can avoid this behavior by either creating
;;
;; - A sliding buffer (using `sliding-buffer`)
;;   This buffer will drop values on a first-in, first-out basis
;; - A dropping buffer (using `dropping-buffer`)
;;   This buffer discards values on a last-in, first-out basis

;; ## Blocking and Parking

;; The put and take functions both have two variants:
;;
;; `<!!` Blocking take - blocks the current thread
;; `<!` Parking take - suspends (but does not block) the current thread
;;
;; `>!!` Blocking put - blocks the current thread
;; `>!` Parking put - suspends (but does not block) the current thread

;; The key difference: parking will **not** consume a thread until
;; finished; however, blocking **consumes** the thread. Since threads
;; are a limited resource, you, the developer must work to avoid
;; introducing starvation in which all threads (in the pool) are
;; blocked and **cannot** make progress until a consuming thread
;; (not from the thread pool) arrives to unblock a thread.

;; For example, the following code creates 1000 **parked** threads.
;; Even though the JVM only has a small number of threads in the thread
;; pool, other code needed a thread will be able to make progress.

;; (let [hi-chan (chan)]
;;   (doseq [n (range 1000)]
;;     (go (>! hi-chan (str "hi " n)))))

;; (let [hi-chan (chan)]
;;   (doseq [n (range 1000)]
;;     (go (>! hi-chan (str "hi " n))))
;;   (doseq [m (range 10)]
;;     (println (<!! hi-chan))))
