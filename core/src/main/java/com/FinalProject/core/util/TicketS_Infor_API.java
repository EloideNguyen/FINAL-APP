package com.FinalProject.core.util;

import android.util.Log;

import com.FinalProject.core.constName.StoreField;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;
import com.FinalProject.core.model.TicketInfor;

public class TicketS_Infor_API {

    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    public static void addTicketInfor(
            String userEmail,
            String ticketClass,
            String eventName,
            int ticketQuantity,
            int ticketPrice,
            int ticketsSold
    ) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Khởi tạo ticket
        TicketInfor newTicket = new TicketInfor();
        newTicket.setTickets_class(ticketClass);
        newTicket.setTickets_quantity(ticketQuantity);
        newTicket.setTickets_price(ticketPrice);
        newTicket.setTickets_sold(ticketsSold);

        db.collection(StoreField.USER_INFOR)
                .whereEqualTo(StoreField.UserFields.EMAIL, userEmail)
                .get()
                .continueWithTask(userResult -> {
                    if (userResult.isSuccessful() && !userResult.getResult().isEmpty()) {
                        String userId = userResult.getResult().getDocuments().get(0).getId();

                        // Trả về task tìm event của user
                        return db.collection(StoreField.EVENTS)
                                .whereEqualTo(StoreField.EventFields.ORGANIZER_UID, userId)
                                .whereEqualTo(StoreField.EventFields.EVENT_NAME, eventName)
                                .get();
                    } else {
                        Log.w("Firestore", "User not found: " + userEmail);
                        return com.google.android.gms.tasks.Tasks.forResult(null);
                    }
                })
                .continueWithTask(eventResult -> {
                    if (eventResult.getResult() != null && !eventResult.getResult().isEmpty()) {
                        String eventId = eventResult.getResult().getDocuments().get(0).getId();

                        DocumentReference eventsRef = db.collection(StoreField.EVENTS).document(eventId);
                        CollectionReference ticketsRef = eventsRef.collection(StoreField.TICKETS_INFOR);

                        // Sử dụng eventName + ticketClass làm documentId để tránh trùng
                        String ticketInforId = eventName + " " + ticketClass;

                        return ticketsRef.document(ticketInforId).set(newTicket.toMap());

                    } else {
                        Log.w("Firestore", "Event not found for user: " + userEmail);
                        return com.google.android.gms.tasks.Tasks.forResult(null);
                    }
                })
                .addOnSuccessListener(docRef -> {
                    Log.d("Firestore", "Ticket added successfully");
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error adding ticket", e));
    }

    public static Task<TicketInventoryUpdateResult> updateTicketInventory(DocumentReference ticketDocRef, int purchaseQuantity) {
        return db.runTransaction(transaction -> applyInventoryUpdate(transaction, ticketDocRef, purchaseQuantity));
    }

    static TicketInventoryUpdateResult applyInventoryUpdate(Transaction transaction,
                                                            DocumentReference ticketDocRef,
                                                            int purchaseQuantity) throws FirebaseFirestoreException {
        DocumentSnapshot ticketSnapshot = transaction.get(ticketDocRef);

        Long currentQuantity = ticketSnapshot.getLong(StoreField.TicketFields.TICKETS_QUANTITY);
        Long currentSold = ticketSnapshot.getLong(StoreField.TicketFields.TICKETS_SOLD);
        Long priceEach = ticketSnapshot.getLong(StoreField.TicketFields.TICKETS_PRICE);

        if (currentQuantity == null || currentSold == null || priceEach == null) {
            throw new FirebaseFirestoreException(
                    "Missing ticket inventory data",
                    FirebaseFirestoreException.Code.DATA_LOSS
            );
        }

        try {
            TicketInventoryUpdateResult result = calculateInventoryUpdate(currentQuantity, currentSold, purchaseQuantity, priceEach);
            transaction.update(ticketDocRef,
                    StoreField.TicketFields.TICKETS_QUANTITY, result.getRemainingQuantity(),
                    StoreField.TicketFields.TICKETS_SOLD, result.getUpdatedSold()
            );
            return result;
        } catch (IllegalArgumentException exception) {
            throw new FirebaseFirestoreException(
                    exception.getMessage(),
                    FirebaseFirestoreException.Code.ABORTED
            );
        }
    }

    public static TicketInventoryUpdateResult calculateInventoryUpdate(long currentQuantity,
                                                                        long currentSold,
                                                                        int purchaseQuantity,
                                                                        long priceEach) {
        if (purchaseQuantity <= 0) {
            throw new IllegalArgumentException("Purchase quantity must be positive");
        }

        long remainingQuantity = currentQuantity - purchaseQuantity;
        if (remainingQuantity < 0) {
            throw new IllegalArgumentException("Not enough tickets available");
        }

        long updatedSold = currentSold + purchaseQuantity;

        return new TicketInventoryUpdateResult(
                (int) priceEach,
                (int) remainingQuantity,
                (int) updatedSold
        );
    }

    public static class TicketInventoryUpdateResult {
        private final int priceEach;
        private final int remainingQuantity;
        private final int updatedSold;

        TicketInventoryUpdateResult(int priceEach, int remainingQuantity, int updatedSold) {
            this.priceEach = priceEach;
            this.remainingQuantity = remainingQuantity;
            this.updatedSold = updatedSold;
        }

        public int getPriceEach() {
            return priceEach;
        }

        public int getRemainingQuantity() {
            return remainingQuantity;
        }

        public int getUpdatedSold() {
            return updatedSold;
        }
    }

}
