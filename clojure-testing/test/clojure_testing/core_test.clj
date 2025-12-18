(ns clojure-testing.core-test
  (:require [clojure.test :refer :all]
            [clojure-testing.core :refer :all]))

(deftest test-non-blank?
  (testing "Succeeds on empty string"
    (is (= false (non-blank? "")))))
