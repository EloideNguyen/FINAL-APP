package com.FinalProject.core.util;

import android.util.Log;

import com.FinalProject.core.constName.StoreField;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.FinalProject.core.model.TicketItem;
import com.FinalProject.core.model.Orders;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.FinalProject.core.util.TicketS_Infor_API.TicketInventoryUpdateResult;

public class Order_API {
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public static void addOrder(
            String userEmail,
            String eventName,
            String ticketClass,
            int orderQuantity,
            String paymentMethod
    ) {
        AtomicReference<String> userRef = new AtomicReference<>();

        db.collection(StoreField.USER_INFOR)
                .whereEqualTo(StoreField.UserFields.EMAIL, userEmail)
                .get()
                .continueWithTask(userResult -> {
                    if (userResult.isSuccessful() && userResult.getResult() != null && !userResult.getResult().isEmpty()) {
                        userRef.set(userResult.getResult().getDocuments().get(0).getId());

                        return db.collection(StoreField.EVENTS)
                                .whereEqualTo(StoreField.EventFields.EVENT_NAME, eventName)
                                .get();
                    } else {
                        Log.w("Firestore", "User not found: " + userEmail);
                        return Tasks.forException(new IllegalStateException("User not found"));
                    }
                })
                .continueWithTask(eventResult -> {
                    if (eventResult.isSuccessful() && eventResult.getResult() != null && !eventResult.getResult().isEmpty()) {
                        String eventId = eventResult.getResult().getDocuments().get(0).getId();

                        return db.collection(StoreField.EVENTS)
                                .document(eventId)
                                .collection(StoreField.TICKETS_INFOR)
                                .whereEqualTo(StoreField.TicketFields.TICKETS_CLASS, ticketClass)
                                .get();
                    } else {
                        Log.w("Firestore", "Event not found: " + eventName);
                        return Tasks.forException(new IllegalStateException("Event not found"));
                    }
                })
                .continueWithTask(ticketResult -> {
                    if (ticketResult.isSuccessful() && ticketResult.getResult() != null && !ticketResult.getResult().isEmpty()) {
                        QuerySnapshot querySnapshot = ticketResult.getResult();
                        DocumentSnapshot ticketSnapshot = querySnapshot.getDocuments().get(0);
                        DocumentReference ticketDocRef = ticketSnapshot.getReference();
                        String ticketId = ticketSnapshot.getId();

                        return TicketS_Infor_API.updateTicketInventory(ticketDocRef, orderQuantity)
                                .continueWithTask(updateTask -> {
                                    if (!updateTask.isSuccessful()) {
                                        Exception error = updateTask.getException();
                                        Log.e("Firestore", "Failed to update ticket inventory", error);
                                        return Tasks.forException(error);
                                    }

                                    TicketInventoryUpdateResult updateResult = updateTask.getResult();
                                    int totalPrice = orderQuantity * updateResult.getPriceEach();
                                    String userId = userRef.get();

                                    TicketItem ticketItem = new TicketItem(ticketId, orderQuantity);
                                    List<TicketItem> ticketItems = new ArrayList<>();
                                    ticketItems.add(ticketItem);

                                    Orders newOrder = new Orders(
                                            userId,
                                            totalPrice,
                                            false,
                                            ticketItems,
                                            paymentMethod,
                                            ""
                                    );

                                    return db.collection(StoreField.ORDERS)
                                            .add(newOrder.toMap());
                                });
                    } else {
                        Log.w("Firestore", "Ticket info not found for event: " + eventName);
                        return Tasks.forException(new IllegalStateException("Ticket information not found"));
                    }
                })
                .addOnSuccessListener(docRef -> {
                    Log.d("Firestore", "Order added successfully");
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error adding order", e));
    }

}
