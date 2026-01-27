(ns warehouse.core
  (:gen-class)
  (:require [clojure.core.async :as async
             :refer [>! <! >!! <!! go chan buffer close! alts!!]]))

;; Models a virtual warehouse.
;;
;; This example uses the code from the
;; [blog post by Brad Cypert](https://www.bradcypert.com/clojure-async/).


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


(defn -main [& args]
  (load-items-into-channel (generate-random-items) warehouse-channel))
