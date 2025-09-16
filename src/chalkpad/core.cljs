(ns chalkpad.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]))

(defonce !state (r/atom {:count 0}))

(defn app []
  (let [{:keys [count]} @!state]
    [:main {:style {:display "grid"
                    :place-items "center"
                    :min-height "100vh"
                    :gap "12px"
                    :font-family "system-ui,-apple-system,Segoe UI,Roboto,sans-serif"}}
     [:h1 "Reagent 2 + shadow-cljs"]
     [:p (str "Count: " count)]
     [:div {:style {:display "flex" :gap "8px"}}
      [:button {:on-click #(swap! !state update :count inc)} "+1"]
      [:button {:on-click #(swap! !state update :count dec)} "-1"]
      [:button {:on-click #(reset! !state {:count 0})} "Reset"]]]))

(defn mount! []
  (when-let [el (.getElementById js/document "app")]
    (rdom/render [app] el)))

;; Called after code reloads in watch mode
(defn ^:dev/after-load reload []
  (mount!))

(defn init []
  (mount!))
