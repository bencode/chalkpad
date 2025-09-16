(ns chalkpad.core
  (:require [reagent.core :as r]
            [reagent.dom.client :as rdomc]
            [chalkpad.ui.blocks :as ui]
            [chalkpad.styles :as styles]))

(defn app []
  [:main.main
   [ui/editor-root]])

(defonce !root (atom nil))

(defn mount! []
  (when-let [el (.getElementById js/document "app")]
    (when-not @!root
      (reset! !root (rdomc/create-root el)))
    (rdomc/render @!root [app])))

;; Called after code reloads in watch mode
(defn ^:dev/after-load reload []
  (mount!))

(defn init []
  (styles/inject-styles!)
  (mount!))
