(ns scratch-clj-camp.core
  (:require [clojure.string :as c-str]
            [java-time :as jt]
            [java-time.interval :as jti]))

(jt/local-date 2015 10)
(jt/local-time 18 26 17)
(jt/local-time "HH:mm:ss" "18:30:22")

#_(jti/interval (jt/local-time "HHmm" "1823")
                (jt/local-time "HHmm" "1841"))

;; 1823 1841 Learned some Clojure
(defn parse-line [line]
  (let [raw-parts (c-str/split (c-str/trim line)
                               #"\s+"
                               3)
        start (jt/local-time "HHmm" (get raw-parts 0))
        stop (jt/local-time "HHmm" (get raw-parts 1))
        ;;description (get raw-parts 2)
        description (last raw-parts)
        duration (jt/as (jt/duration start stop) :hours)]
    {:start start
     :stop stop
     :description description
     :duration duration}))

(def parsed-line (parse-line "1830 2030 foo bar baz"))
parsed-line

(defn line->activity [line]
  (-> line
      ;; read-line
      parse-line
      ;; Typically do not create "activity class"; simply use a `map`.
      println))
(line->activity "   1830 2030 foo bar baz")
