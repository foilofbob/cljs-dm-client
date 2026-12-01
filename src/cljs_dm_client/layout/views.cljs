(ns cljs-dm-client.layout.views
  (:require
   [cljs-dm-client.campaign-select.events :as campaign-events]
   [cljs-dm-client.navigation.views :refer [nav-button]]
   [cljs-dm-client.logout.views :refer [logout-link]]
   [re-frame.core :refer [dispatch subscribe] :as re-frame]))

(def page-mappings
  [{:id   :timeline
    :name "Timeline"}
   {:id   :npcs
    :name "NPCs"}
   {:id   :party
    :name "Players"}
   {:id   :player-stories
    :name "Player Stories"}
   {:id   :locations
    :name "Locations"}
   {:id   :xp-tracker
    :name "XP Tracker"}
   {:id   :miscellaneous
    :name "Miscellaneous"}
   {:id   :spells
    :name "Spells"}])

(defn header-content []
  (let [campaign @(subscribe [:selected-campaign])
        current-panel @(subscribe [:active-panel-key])]
    [:div.header-content
     [:div.campaign
      [:h2.subtitle (:name campaign)]
      [nav-button {:content "Campaigns"
                   :handler [::campaign-events/select-campaign nil]
                   :target  :campaign-select
                   :link?   true}]]
     [:h1.current-panel
      (->> page-mappings
           (filter #(= current-panel (:id %)))
           first
           :name)]]))

(defn toggle [{:keys [container-class
                      content-class
                      label
                      position-class
                      toggle-key]}
              & content]
  (let [expanded? @(subscribe [:toggle-toggled? toggle-key])]
    [:div {:class [container-class (if expanded? :expanded :closed)]}
     (when expanded?
       [:div.hidden-toggle-pane {:on-click #(dispatch [:clear-toggle toggle-key])}])
     [:div.container-toggle {:class position-class
                             :on-click #(dispatch [:set-toggle toggle-key])}
      [:span label]]
     [:div {:class content-class}
      content]]))

(defn left-nav []
  (let [current-panel @(subscribe [:active-panel-key])]
    [toggle {:container-class :left-nav-container
             :content-class   :left-nav
             :label           "Navigation"
             :position-class  :left-toggle
             :toggle-key      :nav}
     (for [{id :id name :name handler :handler} page-mappings]
       ^{:key id}
       [nav-button {:key     id
                    :active? (= current-panel id)
                    :content name
                    :handler handler
                    :target  id}])]))

(defn right-panel-toggle [label & content]
  [toggle {:container-class :right-toggle-container
           :content-class   [:right-panel :toggle]
           :label           label
           :position-class  :right-toggle
           :toggle-key      :right-toggle}
   content])

(defn campaign-panel [& panel-content]
  [:div.campaign-manager {:key :campaign-panel}
   [header-content]
   (into [:div.campaign-body-content
          [left-nav]]
         panel-content)
   [logout-link]])

(def loading-spinner
  [:div.loader {:key :loading-spinner}])

(defn page-error []
  (let [error-str @(subscribe [:page-error])]
    [:div.page-error {:key :page-error} error-str]))

(defn loading-wrapper [{:keys [loading-handler container content right-panel-content]}]
  (let [loading-status     @(subscribe [:loading-status])
        page-error         @(subscribe [:page-error])
        show-page-overlay? @(subscribe [:action-status-working?])]
    [:<>
     (when show-page-overlay?
       [:div.action-working
        loading-spinner])
     (when (seq page-error)
       [:div.page-error page-error])
     (into container
           [(case loading-status
              :success content
              loading-spinner)])]))
