(ns clojure-testing.core-test
  (:require [clojure.test :refer :all]
            [clojure-testing.core :refer :all]))

(deftest test-non-blank?
  (testing "An empty string **is** blank"
    (is (= false (non-blank? "")))
    (is (= false (non-blank? " ")))
    (is (= false (non-blank? "\t"))))
  (testing "A non-empty string **is not** blank"
    (is (= true (non-blank? "a")))))
