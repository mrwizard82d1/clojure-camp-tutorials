(ns clojure-testing.core
  (:require [clojure.string :as c-str]))

(def non-blank? (complement c-str/blank?))
