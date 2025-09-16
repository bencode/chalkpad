(ns chalkpad.ui.blocks
  (:require [reagent.core :as r]
            [chalkpad.state :as st]))

(defn markdown-block [{:keys [id content editing?]}]
  [:div.placeholder "Markdown block placeholder"])

(defn code-block [{:keys [id content lang editing?]}]
  [:div.placeholder "Code block placeholder"])

(defn block [b]
  [:div.block
   [:div.block-toolbar
    [:button {:on-click #(st/move-block! (:id b) :up)} "上移"]
    [:button {:on-click #(st/move-block! (:id b) :down)} "下移"]
    [:button.danger {:on-click #(st/remove-block! (:id b))} "删除"]]
   [:div.block-content
    (case (:type b)
      :markdown [markdown-block b]
      :code [code-block b]
      [:div.placeholder "未知类型"])]])

(defn editor-root []
  [:div.container
   [:div.header
    [:h1 "Chalkpad"]
    [:p "交互式内容创作 —— 文本、代码与组件的结合。"]
    [:div.button-group
     [:button "新增 Markdown"]
     [:button "新增 代码"]]]
   [:div "Testing basic structure"]])