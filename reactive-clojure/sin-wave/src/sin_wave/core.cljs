(ns sin-wave.core)

(defn on-js-reload []
  ;; optionally touch your app-state to force rerendering depending on
  ;; your application
  ;; (swap! app-state update-in [:__figwheel_counter] inc)
)

(.log js/console "Hello ClojureScript!")

(defn canvas []
  (.getElementById js/document "myCanvas"))
(.log js/console "Canvas" (canvas))

(defn ctx []
  (.getContext (canvas) "2d"))
(.log js/console "Context" (ctx))

;; Create a number of "abbreviated references" for rxjs functions
(def rx-interval js/rxjs.interval)
(def rx-take js/rxjs.operators.take)
(def rx-map js/rxjs.operators.map)

;; We generate an infinite sequence of numbers at 10ms intervals.
(def app-time (rx-interval 1000))

;; Let's make certain `app-time` works as expected by looking at 5
;; time intervals.
(-> app-time
    (.pipe (rx-take 5))
    (.subscribe (fn [n]
                  (.log js/console n))))

;; Convert degrees to radians
(defn deg-to-rad [x]
  (* (/ Math/PI 180) x))

;; (.log js/console (deg-to-rad 90))
;; (.log js/console (deg-to-rad 180))
;; (.log js/console (deg-to-rad 270))
;; (.log js/console (deg-to-rad 360))

(defn sine-coord [x]
  (let [sin (Math/sin (deg-to-rad x))
        y (- 100 (* sin 90))]
    {:x x
     :y y
     :sin sin}))

;; (.log js/console (str (sine-coord 50)))

(def sine-wave
  (.pipe app-time (rx-map sine-coord)))

;; (-> app-time
;;     (.pipe (rx-take 5))
;;     (.subscribe (fn [x]
;;                   (.log js/console x)
;;                   (.log js/console (sine-coord x)))))
