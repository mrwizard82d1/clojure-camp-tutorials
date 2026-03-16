(ns hyperphor.way.demo.app
  (:require
   ["react-dom/client" :refer [createRoot]]
   [re-frame.core :as rf]
   [hyperphor.way.ui.init :as init]
   [hyperphor.way.tabs :as tabs]
   [hyperphor.way.flash :as flash]
   [hyperphor.way.modal :as modal]
   [hyperphor.way.web-utils :as wu]
   [hyperphor.way.demo.heatmap :as hm]
   [hyperphor.way.demo.heatmap2 :as hm2]
   [hyperphor.way.demo.violin :as vi]
   [hyperphor.way.demo.blocknote :as bn]
   [hyperphor.way.demo.grid :as grid]
   [hyperphor.way.demo.lline :as lline]
   [hyperphor.way.demo.forms :as forms]
   [hyperphor.way.demo.draggable :as drag]
   )) 

(def debug?
  ^boolean goog.DEBUG)

;;; TODO some of this belongs in way, not demo

;;; Generated from README.md by markdown/->hiccup and some light editing. 
(defn about
  []
  [:div.p-3
   [:p
    [:a {:href "https://github.com/mtravers/way"} "Source"]]
   [:div
    [:div.alert.alert-info "The way that can be named is not the eternal way. – Lao Tzu"]
    [:p "A base for building data-oriented websites it Clojure, ClojureScript, and Vega."]
    [:h2 {:id "features"} "Features"]
    [:ul
     [:li [:<> "Web infrastructure"]]
     [:li [:<> "Web utilities (spinners, modals, forms, etc)"]]
     [:li [:<> "Vega tooling for clustered heatmaps"]]
     [:li [:<> "Vega tooling for violin diagrams"]]
     [:li [:<> "Ag-grid wrapping for data tables"]]
     [:li [:<> "OAuth support"]]]
    [:h2 {:id "clustered-heatmaps"} "Clustered Heatmaps"]
    [:figure.image [:img {:src "https://raw.githubusercontent.com/mtravers/way/main/doc/assets/heatmap.png", :alt "" :style {:max-width  "500px"}}] ]
    [:p
     "Clustered heatmaps are a powerful data visualization technique that combines the functionalities of heatmaps and hierarchical clustering. A heatmap uses color to represent the values in a data matrix, allowing for an immediate visual assessment of patterns and trends. Each cell in the matrix is colored according to its value, making it easy to spot anomalies and relationships within the data."]
    [:p
     "Hierarchical clustering groups similar data points into clusters based on their characteristics, creating a tree (dendrogram)."]
    [:p
     "When these two techniques are combined, the rows and columns of the heatmap are reordered based on the clustering results, grouping similar data points together. This reordering makes the patterns and relationships within the data more apparent. Clustered heatmaps are particularly useful for identifying patterns, reducing data complexity, and revealing hidden structures within large data sets."]
    [:p "The code to generate clustered heatmaps is actually pretty simple, and lives in two files:"]
    [:ul
     [:li [:<> [:a {:href "https://github.com/mtravers/way/blob/main/src/cljs/hyperphor/way/cheatmap.cljs"} "Vega specification generator"]]]
     [:li [:<> [:a {:href "https://github.com/mtravers/way/blob/main/src/cljc/hyperphor/way/cluster.cljc"} "Clustering"]]]]
    [:p
     "A "
     [:a {:href "https://github.com/mtravers/way/blob/main/src/cljs/hyperphor/way/demo/heatmap.cljs#L167"} "simple example"]
     " of use."]
    [:h2 {:id "license"} "Credits"]
    [:p "Designed and coded by Mike Travers"]
    [:p "Copyright © 2020-2026 " [:a {:href "http://hyperphor.com"} "Hyperphor"]]]])

(defn header
  []
  [:div.header
   [:h1 "Way"
    [:span.m-3 
     (when @(rf/subscribe [:loading?])
       (wu/spinner 1))]
    ]])

(rf/reg-sub
 :left
 (fn [db _]
   (:left db)))

(rf/reg-event-db
 :set-left
 (fn [db [_ value]]
   (prn "left value: " value)
   (assoc db :left value)))

(defn on-left-click [ev]
  (let [_ (cljs.pprint/pprint {:event-details (js->clj ev)})
        _ (prn "Event target:" (.-target ev))
        _ (prn "Event type:" (.-type ev))
        number-text (.-value ev)
        _           (prn number-text)
        number      (js/parseInt number-text)
        _           (prn number)]
    (rf/dispatch [:set-left number])))

(defn hello-world []
  (let [left @(rf/subscribe [:left])]
    [:div
     [:div.vstack
      [:input {:id :left
               :on-click on-left-click}]
        [:input {:id :right
                :value 0}]
        [:span {:id :sum} 0]]]))

(defn app-ui
  []
  [:div
   [modal/modal]
   [header]
   [flash/flash]
   [tabs/tabs-nav
    :tab
    (array-map
     :home about
     :data_grid grid/ui
     :multiple_grid grid/ui-multiple
     :forms forms/ui
     :data_flow lline/ui
     :heatmap_basic hm/ui
     :heatmap_flex hm2/ui
     :violin vi/ui
     :rich_text bn/main-page
     :draggable drag/view
     :hello_world hello-world
     )]
   ])

(defn ^:export init
  []
  (init/init app-ui nil)
  )
