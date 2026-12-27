(ns cljs-dm-client.navigation.events
  (:require
   [re-frame.core :refer [dispatch reg-event-fx]]
   [cljs-dm-client.utils :as utils]))

(defn navigation-dispatch
  [route]
  (dispatch [::navigate (:handler route)]))

(reg-event-fx
 :redirect
 (fn [{db :db} [_ target]]
   {:navigate target}))

(reg-event-fx
 ::navigate
 (fn [{db :db} [_ target]]
   (let [panel (keyword (str (name target) "-panel"))
         page-load-event (keyword (str (name target) "-page-load"))]
     (utils/update-in-session {:current-page target})
     {:db (-> db
              (assoc :page-data {})
              (assoc :loading-status :loading)
              (assoc :active-panel panel))
      :fx [[:dispatch [page-load-event]]]})))
