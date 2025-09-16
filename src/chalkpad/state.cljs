(ns chalkpad.state)

(defonce !doc
  (atom {:blocks [{:id 1 :type :markdown :content "# 欢迎来到 Chalkpad\n\n- 点击编辑开始输入\n- 使用工具栏添加区块" :editing? false}
                  {:id 2 :type :code :lang :javascript :content "console.log('Hello JS from block!')" :editing? false}
                  {:id 3 :type :code :lang :clojurescript :content "(js/console.log \"Hello CLJS from block!\")" :editing? false}]}))

(defn new-id [st]
  (inc (reduce max 0 (map :id (:blocks st)))))

(defn add-block! [type]
  (swap! !doc (fn [st]
                (let [id (new-id st)
                      block (case type
                              :markdown {:id id :type :markdown :content "" :editing? true}
                              :code {:id id :type :code :lang :javascript :content "" :editing? true})]
                  (update st :blocks conj block)))))

(defn update-block! [id k v]
  (swap! !doc update :blocks
         (fn [bs]
           (mapv (fn [b] (if (= (:id b) id) (assoc b k v) b)) bs))))

(defn remove-block! [id]
  (swap! !doc update :blocks (fn [bs] (vec (remove #(= (:id %) id) bs)))))

(defn move-block! [id dir]
  (swap! !doc update :blocks
         (fn [bs]
           (let [idx (.indexOf (to-array bs) (first (filter #(= (:id %) id) bs)))
                 j (case dir :up (max 0 (dec idx)) :down (min (dec (count bs)) (inc idx)) idx)]
             (if (or (neg? idx) (= idx j))
               bs
               (let [bi (nth bs idx)
                     bj (nth bs j)]
                 (-> bs (assoc idx bj) (assoc j bi))))))))

