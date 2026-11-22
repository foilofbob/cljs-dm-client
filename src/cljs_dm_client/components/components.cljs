(ns cljs-dm-client.components.components
  (:require
   [reagent.core :as r]
   ["reactstrap/lib/Modal" :default Modal]
   ["reactstrap/lib/ModalBody" :default ModalBody]
   ["reactstrap/lib/ModalFooter" :default ModalFooter]
   ["reactstrap/lib/ModalHeader" :default ModalHeader]
   [re-frame.core :refer [dispatch
                          reg-event-db
                          reg-event-fx
                          reg-sub
                          subscribe]]))

(reg-event-db
 :set-edit-object
 (fn [db [_ path object]]
   (assoc-in db [:page-data path] object)))

(reg-event-db
 :update-edit-field
 (fn [db [_ path field value]]
   (assoc-in db [:page-data path field] value)))

(reg-sub
 :edit-object
 (fn [db [_ path]]
   (-> db :page-data path)))

(defn logical-division [{:keys [text left right class]}]
  [:div.logical-division (when class {:class class})
   [:hr.section-divider.top]
   [:div
    (when left
      [:div.left left])
    [:h3 text]
    (when right [:div.right right])]
   [:hr.section-divider.bottom]])

(def accent-colors
  ["pastel-purple"
   "pastel-yellow"
   "pastel-teal"
   "pastel-red"
   "pastel-blue"
   "pastel-green"])

(defn idx->accent-class [idx]
  (get accent-colors (mod idx (count accent-colors))))

(defn toggle-container [{:keys [id title desc header-class edit-fn]} content]
  (let [toggled? @(subscribe [:toggle-toggled? id])]
    [:div.toggle-container
     [:div.toggle-header {:class header-class}
      [:button.action-button.toggle {:type     :button
                                     :on-click #(dispatch [:update-toggles id])}
       (if toggled? "-" "+")]
      [:div.toggle-title title]
      [:div.toggle-description desc]
      (when edit-fn
        [:button.edit-button {:type     :button
                              :on-click edit-fn}])]
     (when toggled?
       content)]))

(reg-event-db
 :set-modal-data
 (fn [db [_ data]]
   (assoc-in db [:page-data :modal-data] data)))

(reg-sub
 :modal-data
 (fn [db [_]]
   (-> db :page-data :modal-data)))

(reg-event-fx
 :open-confirmation-modal
 "The modal will have been created with the function defined, pass in the data that the function call."
 (fn [{db :db} [_ data]]
   {:fx [[:dispatch [:set-modal-data data]]
         [:dispatch [:toggle-modal :confirmation-modal]]]}))

(defn confirmation-modal
  "Pass in the function to trigger on confirmation"
  [confirm-action]
  (let [modal-id   :confirmation-modal
        show?      @(subscribe [:modal-open? modal-id])
        modal-data @(subscribe [:modal-data])]
    [:> Modal {:is-open  show?
               :toggle   #(dispatch [:toggle-modal modal-id])
               :size     :sm
               :backdrop :static}
     [:> ModalHeader "Are you sure?"]
     [:> ModalBody {:class :modal-body}
      "This action cannot be undone."]
     [:> ModalFooter {:class :modal-footer-buttons}
      [:button.action-link {:on-click #(dispatch [:toggle-modal modal-id])}
       "Cancel"]
      [:button.action-button {:on-click #(dispatch [confirm-action modal-data])}
       "Confirm"]]]))
