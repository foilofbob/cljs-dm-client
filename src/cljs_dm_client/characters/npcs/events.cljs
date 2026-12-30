(ns cljs-dm-client.characters.npcs.events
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
 :npcs-page-load
 (utils/page-loader
  [::page-load-dispatcher]
  [::fetch-npcs-success
   ::events/fetch-items-success
   ::events/fetch-spellbooks-success
   :fetch-spells-success]
  [::fetch-npcs-failure
   ::events/fetch-items-failure
   ::events/fetch-spellbooks-failure
   :fetch-spells-failure]
  true
  (fn []
    (when-let [focus-name (utils/get-query-param "focus")]
      [::focus-npc-by-name focus-name]))))

(reg-event-fx
 ::page-load-dispatcher
 (fn [_ _]
   {:dispatch-n [[::fetch-npcs]
                 [::events/fetch-items]
                 [::events/fetch-spellbooks]
                 [:fetch-spells]]}))

(reg-event-fx
 ::fetch-npcs
 (fn [{:keys [db]} _]
   {:http-xhrio {:method          :get
                 :uri             (str base-url "/campaign/" (-> db :selected-campaign :id) "/npcs")
                 :response-format (ajax/json-response-format {:keywords? true})
                 :on-success      [::fetch-npcs-success]
                 :on-failure      [:failure-with-refresh-fx
                                   [::fetch-npcs]
                                   [::fetch-npcs-failure]]}}))

(reg-event-db
 ::fetch-npcs-success
 (fn [db [_ response]]
   (utils/standard-success-handler db :npcs response)))

(reg-event-fx
 ::fetch-npcs-failure
 identity)

; Auto-focus (expand) an NPC's card by matching the provided name
; (case-insensitive) against the NPCs in the DB. Dispatches :set-toggle
; with the matching NPC's toggle ID. Does nothing if no match is found.
(reg-event-fx
 ::focus-npc-by-name
 (fn [{:keys [db]} [_ npc-name]]
   (let [npcs (or (-> db :page-data :npcs) [])
         match (some->> npcs
                        (filter #(= (str/lower-case npc-name)
                                    (str/lower-case (:name %))))
                        first)]
     (when match
       {:fx [[:dispatch [:set-toggle (str "toggle-" (:id match) "-" (-> match :name csk/->PascalCase))]]]}))))
