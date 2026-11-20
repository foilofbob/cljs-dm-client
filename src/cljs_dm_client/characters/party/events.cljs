(ns cljs-dm-client.characters.party.events
  (:require
   [ajax.core :as ajax]
   [camel-snake-kebab.core :as csk]
   [camel-snake-kebab.extras :as cske]
   [cljs-dm-client.config :refer [base-url]]
   [cljs-dm-client.utils :as utils]
   [clojure.set :refer [rename-keys]]
   [re-frame.core :refer [reg-event-db reg-event-fx]]
   [cljs-dm-client.characters.events :as events]))

(reg-event-fx
 :party-page-load
 (utils/page-loader
  [::page-load-dispatcher]
  [::fetch-players-success
   ::events/fetch-items-success
   ::events/fetch-spellbooks-success
   :fetch-spells-success]
  [::fetch-players-failure
   ::events/fetch-items-failure
   ::events/fetch-spellbooks-failure
   :fetch-spells-failure]))

(reg-event-fx
 ::page-load-dispatcher
 (fn [_ _]
   {:dispatch-n [[::fetch-players]
                 [::events/fetch-items]
                 [::events/fetch-spellbooks]
                 [:fetch-spells]]}))

(reg-event-fx
 ::fetch-players
 (fn [{:keys [db]} _]
   {:http-xhrio {:method          :get
                 :uri             (str base-url "/campaign/" (-> db :selected-campaign :id) "/players")
                 :response-format (ajax/json-response-format {:keywords? true})
                 :on-success      [::fetch-players-success]
                 :on-failure      [:failure-with-refresh-fx
                                   [::fetch-players]
                                   [::fetch-players-failure]]}}))

(reg-event-db
 ::fetch-players-success
 (fn [db [_ response]]
   (utils/standard-success-handler db :players response)))

(reg-event-fx
 ::fetch-players-failure
 identity)
