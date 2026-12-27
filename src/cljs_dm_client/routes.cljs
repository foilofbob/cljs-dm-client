(ns cljs-dm-client.routes
  (:require
   [bidi.bidi :as bidi]
   [pushy.core :as pushy]
   [re-frame.core :refer [dispatch reg-event-db reg-fx]]
   [cljs-dm-client.navigation.events :refer [navigation-dispatch]]
   [cljs-dm-client.utils :as utils]))

(defmulti panels identity)
(defmethod panels :default [] [:div "No panel found for this route."])

(def routes
  (atom
   ["/" {""               :login
         "campaigns"      :campaign-select
         "locations"      :locations
         "miscellaneous"  :miscellaneous
         "npcs"           :npcs
         "party"          :party
         "player-stories" :player-stories
         "timeline"       :timeline
         "xp-tracker"     :xp-tracker
         "spells"         :spells}]))

(defn parse
  [url]
  (bidi/match-route @routes url))

(defn url-for
  [& args]
  (apply bidi/path-for (into [@routes] args)))

(reg-event-db
 ::set-active-panel
 (fn [db [_ active-panel]]
   (assoc db :active-panel active-panel)))

(defn panel-dispatch
  [route]
  (let [panel (keyword (str (name (:handler route)) "-panel"))]
    (dispatch [::set-active-panel panel])))

(defonce history
  (pushy/pushy navigation-dispatch parse))

(defn navigate!
  [handler]
  (pushy/set-token! history (url-for handler)))

(defn start!
  []
  (pushy/start! history))

(reg-fx
 :navigate
 (fn [handler]
   (utils/update-in-session {:current-page handler})
   (navigate! handler)))
