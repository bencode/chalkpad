(ns chalkpad.ui.codemirror
  (:require [reagent.core :as r]
            [goog.object :as gobj]
            ["@codemirror/state" :refer [EditorState]]
            ["@codemirror/view" :refer [EditorView keymap highlightActiveLine drawSelection lineNumbers]]
            ["@codemirror/language" :refer [indentOnInput syntaxHighlighting defaultHighlightStyle]]
            ["@codemirror/lang-markdown" :refer [markdown]]
            ["@codemirror/lang-javascript" :refer [javascript]]
            ["@nextjournal/clojure-mode" :refer [clojure]]))

(defn- lang->ext [lang]
  (case lang
    :markdown (markdown)
    :javascript (javascript)
    :clojurescript (clojure)
    ;; default: plain JS mode for unknown
    (javascript)))

(defn view [{:keys [value lang on-change editable?]
             :or {editable? true}}]
  (r/with-let [!container (atom nil)
               !view      (atom nil)
               !prev      (atom {:lang nil :editable? nil})
               mount!     (fn []
                            (when-let [el @!container]
                              (let [update-ext (.of (.-updateListener EditorView)
                                                    (fn [^js u]
                                                      (when (and (true? (gobj/get u "docChanged")) on-change)
                                                        (on-change (.. u -state -doc (toString))))))
                                    editable-ext (.of (.-editable EditorView) (boolean editable?))
                                    exts (clj->js [lineNumbers
                                                   (drawSelection)
                                                   (highlightActiveLine)
                                                   (syntaxHighlighting defaultHighlightStyle)
                                                   (indentOnInput)
                                                   (lang->ext lang)
                                                   update-ext
                                                   editable-ext])
                                    state (.create EditorState #js{:doc (or value "") :extensions exts})
                                    v (EditorView. #js{:state state :parent el})]
                                (reset! !view v)
                                (reset! !prev {:lang lang :editable? editable?}))))]
    ;; create if missing
    (when (and @!container (nil? @!view)) (mount!))
    ;; re-create on lang/editable? change
    (when (and @!view (not= @!prev {:lang lang :editable? editable?}))
      (.destroy @!view)
      (reset! !view nil)
      (mount!))
    ;; sync external value -> editor
    (when-let [v @!view]
      (let [cur (.toString (.-doc (.-state v)))
            next (or value "")]
        (when (not= cur next)
          (.dispatch v #js{:changes #js{:from 0 :to (.. v -state -doc -length)
                                        :insert next}}))))
    [:div {:ref #(reset! !container %)
           :style {:border "1px solid #e5e7eb" :borderRadius 6}}]
    (r/finally
      (when-let [v @!view]
        (.destroy v)))) )
