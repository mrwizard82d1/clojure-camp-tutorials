(ns clojure-testing.core-spec
  (:require [speclj.core :refer :all]
            [clojure-testing.core :refer :all]))

(describe "non-blank?"
          (it "is true for arguments with non-whitespace characters"
              (should (non-blank? "a")))
          (it "is false for arguments with whitespace characters"
              (should-not (non-blank? ""))
              (should-not (non-blank? " "))
              (should-not (non-blank? "\t"))))

(run-specs)
