(ns chalkpad.ui.blocks
  (:require [reagent.core :as r]
            [chalkpad.state :as st]))

(defn markdown-block [{:keys [id content editing?]}]
  [:div "Markdown block placeholder"])

(defn code-block [{:keys [id content lang editing?]}]
  [:div "Code block placeholder"])

(defn block [b]
  [:div {:style {:border "1px solid #e5e7eb" :borderRadius 8 :margin "12px 0" :background "#fff"}}
   [:div {:style {:display "flex" :gap 8 :justifyContent "flex-end" :padding "6px 8px" :borderBottom "1px solid #f1f5f9"}}
    [:button {:on-click #(st/move-block! (:id b) :up)} "上移"]
    [:button {:on-click #(st/move-block! (:id b) :down)} "下移"]
    [:button {:on-click #(st/remove-block! (:id b)) :style {:color "#b91c1c"}} "删除"]]
   (case (:type b)
     :markdown [markdown-block b]
     :code [code-block b]
     [:div {:style {:padding 12 :color "#64748b"}} "未知类型"])])

(defn editor-root []
  [:div {:style {:maxWidth 840 :margin "0 auto" :padding "24px 16px" :lineHeight 1.6}}
   [:header
    [:h1 "Chalkpad"]
    [:p {:style {:color "#64748b"}} "交互式内容创作 —— 文本、代码与组件的结合。"]
    [:div {:style {:display "flex" :gap 8}}
     [:button "新增 Markdown"]
     [:button "新增 代码"]]]
   [:div "Testing basic structure"]])