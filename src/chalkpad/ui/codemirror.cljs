(ns chalkpad.ui.codemirror
  (:require [reagent.core :as r]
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

(defn view [{:keys [value lang on-change editable?] :or {editable? true}}]
  (let [container (r/use-ref nil)
        view-ref  (r/use-ref nil)]
    (r/use-effect
     (fn []
       (when-let [el (.-current container)]
         (let [update-ext (.of (.-updateListener EditorView)
                               (fn [u]
                                 (when (and (.-docChanged u) on-change)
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
           (set! (.-current view-ref) v)))
       (fn []
         (when-let [v (.-current view-ref)]
           (.destroy v)
           (set! (.-current view-ref) nil))))
     #js[lang editable?])
    (r/use-effect
     (fn []
       (when-let [v (.-current view-ref)]
         (let [cur (.toString (.-doc (.-state v)))
               next (or value "")]
           (when (not= cur next)
             (.dispatch v #js{:changes #js{:from 0 :to (.. v -state -doc -length) :insert next}})))))
     #js[value])
    [:div {:ref #(set! (.-current container) %)
           :style {:border "1px solid #e5e7eb" :borderRadius 6}}]))
