;; From Google's AI assisstent

(defonce my-chan (atom nil))

(defn start-process []
  ;; Close existing if re-running
  (when @my-chan (async/close! @my-chan))
  (let [c (async/chan)]
    (reset! my-chan c)
    (async/go-loop []
      (when-let [v (async/<! c)]
        (println "Processing" v)
        (recur)))))

(defn stop-process []
  (when @my-chan
    (async/close! @my-chan)
    (reset! my-chan nil)))

