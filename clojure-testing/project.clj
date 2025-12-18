(defproject clojure-testing "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]]
  :profiles {:dev {:dependencies [[speclj "3.12.0"]]}}
  :aliases {"spec" ["run" "-m" "speclj.main" "--color" "auto" "spec"]}
  :test-paths ["spec"]
  :repl-options {:init-ns clojure-testing.core})
