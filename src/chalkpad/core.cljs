(ns chalkpad.core
  (:require [reagent.core :as r]
            [reagent.dom.client :as rdomc]
            [chalkpad.ui.blocks :as ui]))

(defn app []
  [:main {:style {:background "#f8fafc" :min-height "100vh"}}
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
  (mount!))
