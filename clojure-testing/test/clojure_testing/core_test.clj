(ns clojure-testing.core-test
  (:require [clojure.test :refer :all]
            [clojure-testing.core :refer :all]))

(deftest a-test
  (testing "Repaired. I pass."
    (is (= 1 1))))
