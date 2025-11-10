package com.FinalProject.core.constName;

public class StoreField {

    // 🔹 Tên các collection chính
    public static final String USER_INFOR = "User_Infor";
    public static final String EVENTS = "Events";
    public static final String TICKETS_INFOR = "Tickets_infor";
    public static final String ORDERS = "Orders";

    // 🔹 Field trong collection User_Infor
    public static class UserFields {
        public static final String FULLNAME = "fullname";
        public static final String PHONE = "phone";
        public static final String EMAIL = "email";
        public static final String ROLE = "role";
    }

    // 🔹 Field trong collection Events
    public static class EventFields {
        public static final String EVENT_NAME = "event_name";
        public static final String ORGANIZER_UID = "organizer_uid";
        public static final String EVENT_DATE = "event_date";
        public static final String EVENT_LOCATION = "event_location";
    }

    // 🔹 Field trong collection Tickets_infor
    public static class TicketFields {
        public static final String TICKETS_CLASS = "tickets_class";
        public static final String TICKETS_PRICE = "tickets_price";
        public static final String TICKETS_QUANTITY = "tickets_quantity";
        public static final String TICKETS_SOLD = "tickets_sold";
    }

    // 🔹 Field trong collection Orders
    public static class OrderFields {
        public static final String USER_ID = "user_id";
        public static final String TOTAL_PRICE = "total_price";
        public static final String PAYMENT_STATUS = "payment_status";
        public static final String TICKETS_LIST = "tickets_list";
        public static final String PAYMENT_METHOD = "payment_method";
        public static final String QR_CODE = "qr_code";
    }

}
