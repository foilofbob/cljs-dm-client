(ns cljs-dm-client.characters.party.events
  (:require
   [ajax.core :as ajax]
   [camel-snake-kebab.core :as csk]
   [camel-snake-kebab.extras :as cske]
   [cljs-dm-client.config :refer [base-url]]
   [cljs-dm-client.utils :as utils]
   [clojure.set :refer [rename-keys]]
   [clojure.string :as str]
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
   :fetch-spells-failure]
  true
  (fn []
    (when-let [focus-name (utils/get-query-param "focus")]
      [::focus-character-by-name focus-name]))))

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

; Auto-focus (expand) a character's card by matching the provided name
; (case-insensitive) against the players in the DB. Dispatches :set-toggle
; with the matching character's toggle ID. Does nothing if no match is found.
(reg-event-fx
 ::focus-character-by-name
 (fn [{:keys [db]} [_ character-name]]
   (let [players (or (-> db :page-data :players) [])
         match (some->> players
                        (filter #(= (str/lower-case character-name)
                                    (str/lower-case (:name %))))
                        first)]
     (when match
       {:fx [[:dispatch [:set-toggle (str "toggle-" (:id match) "-" (-> match :name csk/->PascalCase))]]]}))))
