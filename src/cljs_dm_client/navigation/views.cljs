(ns cljs-dm-client.navigation.views
  (:require
   [re-frame.core :refer [dispatch subscribe] :as re-frame]))

;; Expectation is that the passed in handler accepts a callback
(defn nav-button [{:keys [key content handler target link? active?]}]
  (if handler
    [:button {:class [(if link? :action-link :action-button)
                      (when active? :active)]
              :key key
              :on-click #(do (dispatch handler))}
     content]
    [:a {:class [(if link? :action-link :action-button)
                 (when active? :active)]
         :href (str "/" (name target))
         :key key}
     content]))
