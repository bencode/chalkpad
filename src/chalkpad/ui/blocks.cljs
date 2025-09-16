(ns chalkpad.ui.blocks
  (:require [reagent.core :as r]
            [chalkpad.state :as st]
            [chalkpad.ui.codemirror :as cm]
            ["marked" :refer [marked]]))

(defn- md->html [s]
  (try
    (marked (or s ""))
    (catch :default _ "")))

(defn markdown-block [{:keys [id content editing?]}]
  (let [!text (r/useState content)
        text (aget !text 0)
        set-text (aget !text 1)]
    (r/useEffect
     (fn [] (set-text content) js/undefined)
     #js[content])
    [:div {:style {:padding "8px 12px"}}
     (if editing?
       [:div {:style {:display "grid" :gap 8}}
        [cm/view {:value text
                  :lang :markdown
                  :on-change #(set-text %)}]
        [:div {:style {:display "flex" :gap 8}}
         [:button {:on-click #(do (st/update-block! id :content text)
                                  (st/update-block! id :editing? false))} "保存"]
         [:button {:on-click #(st/update-block! id :editing? false)} "取消"]]]
       [:div {:on-double-click #(st/update-block! id :editing? true)
              :style {:cursor "text"}}
        [:div {:dangerouslySetInnerHTML #js{:__html (md->html content)}}]])]))

(defn- lang->label [l]
  (case l
    :clojurescript "ClojureScript"
    :javascript "JavaScript"
    (name l)))

(defn code-block [{:keys [id content lang editing?]}]
  (let [!text (r/useState content)
        text (aget !text 0)
        set-text (aget !text 1)
        !lang (r/useState (name (or lang :javascript)))
        sl (aget !lang 0)
        set-sl (aget !lang 1)
        parsed-lang (keyword sl)]
    (r/useEffect (fn [] (set-text content) js/undefined) #js[content])
    (r/useEffect (fn [] (set-sl (name (or lang :javascript))) js/undefined) #js[lang])
    [:div {:style {:padding "8px 12px"}}
     (if editing?
       [:div {:style {:display "grid" :gap 8}}
        [:div {:style {:display "flex" :gap 8 :alignItems "center"}}
         [:label {:style {:fontSize 12 :color "#555"}} "语言"]
         [:select {:value sl :on-change #(set-sl (.. % -target -value))}
          [:option {:value "javascript"} "JavaScript"]
          [:option {:value "clojurescript"} "ClojureScript"]]
         [:span {:style {:fontSize 12 :color "#999"}} (str "(" (lang->label parsed-lang) ")")]]
        [cm/view {:value text :lang parsed-lang :on-change #(set-text %)}]
        [:div {:style {:display "flex" :gap 8}}
         [:button {:on-click #(do (st/update-block! id :content text)
                                  (st/update-block! id :lang parsed-lang)
                                  (st/update-block! id :editing? false))} "保存"]
         [:button {:on-click #(st/update-block! id :editing? false)} "取消"]]]
       [:div
        [:div {:style {:display "flex" :gap 8 :alignItems "center" :marginBottom 6}}
         [:span {:style {:fontSize 12 :background "#eef2ff" :color "#3730a3" :padding "2px 6px" :borderRadius 4}} (lang->label parsed-lang)]
         [:button {:on-click #(st/update-block! id :editing? true)} "编辑"]]
        [:pre {:style {:background "#0b1021" :color "#e2e8f0" :padding 12 :borderRadius 6 :overflow "auto"}}
         [:code content]]])]))

(defn block [b]
  [:div {:style {:border "1px solid #e5e7eb" :borderRadius 8 :margin "12px 0" :background "#fff"}}
   [:div {:style {:display "flex" :gap 8 :justifyContent "flex-end" :padding "6px 8px" :borderBottom "1px solid #f1f5f9"}}
    [:button {:on-click #(st/move-block! (:id b) :up)} "上移"]
    [:button {:on-click #(st/move-block! (:id b) :down)} "下移"]
    (when (= :markdown (:type b))
      [:button {:on-click #(st/update-block! (:id b) :type :code)} "转为代码"])
    (when (= :code (:type b))
      [:button {:on-click #(st/update-block! (:id b) :type :markdown)} "转为Markdown"])
    [:button {:on-click #(st/remove-block! (:id b)) :style {:color "#b91c1c"}} "删除"]]
   (case (:type b)
     :markdown [markdown-block b]
     :code [code-block b]
     [:div {:style {:padding 12 :color "#64748b"}} "未知类型"])] )

(defn editor-root []
  (let [doc-atom st/!doc
        {:keys [blocks]} @doc-atom]
    [:div {:style {:maxWidth 840 :margin "0 auto" :padding "24px 16px" :lineHeight 1.6}}
     [:header [:h1 "Chalkpad"]
      [:p {:style {:color "#64748b"}} "交互式内容创作 —— 文本、代码与组件的结合。"]
      [:div {:style {:display "flex" :gap 8}}
       [:button {:on-click #(st/add-block! :markdown)} "新增 Markdown"]
       [:button {:on-click #(st/add-block! :code)} "新增 代码"]]]
     (doall (for [b blocks]
              ^{:key (:id b)} [block b]))]))

