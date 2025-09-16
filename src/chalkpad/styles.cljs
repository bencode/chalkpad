(ns chalkpad.styles
  (:require [garden.core :refer [css]]
            [garden.units :as u :refer [px]]
            [garden.color :as color]))

;; 颜色常量
(def colors
  {:background "#f8fafc"
   :white "#ffffff"
   :gray-100 "#f1f5f9"
   :gray-300 "#e5e7eb"
   :gray-500 "#64748b"
   :gray-700 "#334155"
   :red-700 "#b91c1c"
   :blue-50 "#eef2ff"
   :blue-800 "#3730a3"
   :dark-bg "#0b1021"
   :dark-text "#e2e8f0"})

;; 基础样式
(def base-styles
  [[:body {:margin 0
           :font-family "system-ui, -apple-system, sans-serif"
           :line-height 1.6}]

   [:.main {:background (:background colors)
            :min-height "100vh"}]

   [:button {:cursor "pointer"
             :border (str "1px solid " (:gray-300 colors))
             :border-radius (px 4)
             :padding "6px 12px"
             :background (:white colors)
             :font-size (px 14)
             :transition "all 0.2s"}]

   [:button:hover {:background (:gray-100 colors)}]])

;; 布局样式
(def layout-styles
  [[:.container {:max-width (px 840)
                 :margin "0 auto"
                 :padding "24px 16px"
                 :line-height 1.6}]

   [:.header {:margin-bottom (px 24)}
    [:h1 {:margin 0
           :font-size (px 32)
           :font-weight 600
           :color (:gray-700 colors)}]
    [:p {:margin "8px 0 16px 0"
         :color (:gray-500 colors)}]]

   [:.button-group {:display "flex"
                    :gap (px 8)}]])

;; 区块样式
(def block-styles
  [[:.block {:border (str "1px solid " (:gray-300 colors))
             :border-radius (px 8)
             :margin "12px 0"
             :background (:white colors)
             :overflow "hidden"}]

   [:.block-toolbar {:display "flex"
                     :gap (px 8)
                     :justify-content "flex-end"
                     :padding "6px 8px"
                     :border-bottom (str "1px solid " (:gray-100 colors))
                     :background (:gray-100 colors)}]

   [:button.danger {:color (:red-700 colors)}]

   [:button.danger:hover {:background (color/lighten (:red-700 colors) 50)}]

   [:.block-content {:padding "8px 12px"}]

   [:.placeholder {:padding (px 12)
                   :color (:gray-500 colors)
                   :font-style "italic"}]])

;; 代码样式
(def code-styles
  [[:.code-block {:background (:dark-bg colors)
                  :color (:dark-text colors)
                  :padding (px 12)
                  :border-radius (px 6)
                  :overflow "auto"
                  :font-family "Consolas, Monaco, 'Courier New', monospace"}]

   [:.lang-label {:font-size (px 12)
                  :background (:blue-50 colors)
                  :color (:blue-800 colors)
                  :padding "2px 6px"
                  :border-radius (px 4)
                  :display "inline-block"}]])

;; 所有样式
(def all-styles
  (concat base-styles
          layout-styles
          block-styles
          code-styles))

;; 生成 CSS 字符串
(defn generate-css []
  (css all-styles))

;; 注入样式到页面
(defn inject-styles! []
  (when-let [existing (.getElementById js/document "chalkpad-styles")]
    (.remove existing))
  (let [style-el (.createElement js/document "style")]
    (set! (.-id style-el) "chalkpad-styles")
    (set! (.-innerHTML style-el) (generate-css))
    (.appendChild (.-head js/document) style-el)))