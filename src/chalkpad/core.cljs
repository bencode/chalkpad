(ns chalkpad.core
  (:require [goog.dom :as gdom]))

(defn mount! []
  (when-let [el (.getElementById js/document "app")]
    (set! (.-innerHTML el) "Hello, ClojureScript + shadow-cljs!")))

;; Called after code reloads in watch mode
(defn ^:dev/after-load reload []
  (mount!))

(defn init []
  (mount!))

