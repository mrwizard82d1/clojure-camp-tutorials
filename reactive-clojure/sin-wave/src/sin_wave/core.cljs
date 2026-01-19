(ns sin-wave.core
    (:require ))

(defn on-js-reload []
  ;; optionally touch your app-state to force rerendering depending on
  ;; your application
  ;; (swap! app-state update-in [:__figwheel_counter] inc)
)

(.log js/console "Hello ClojureScript!")
