package com.example.uq_assignment;

import java.util.List;

public class ItemData {
    public String title;
    public String description;
    public String category;
    public Partner partner_organization;
    public DateTime datetime;
    public String location;
    public int capacity;
    public boolean is_free;
    public List<String> accessibility;

    public ItemData(String title, String desc, String startDate, String endDate, String startTime, String endTime, String recurrence, String partnerName, int capacity, List<String> accessibilities, String location, String category, boolean isFree) {
        this.title = title;
        this.description = desc;
        this.datetime = new DateTime(startDate, endDate, startTime, endTime, recurrence);
        this.partner_organization = new Partner(partnerName);
        this.capacity = capacity;
        this.accessibility = accessibilities;
        this.location = location;
        this.category = category;
        this.is_free = isFree;
    }

    public class DateTime {
        public String start_date;
        public String end_date;
        public String start_time;
        public String end_time;
        public String recurrence;

        public DateTime(String start_date, String end_date, String start_time, String end_time, String recurrence) {
            this.start_date = start_date;
            this.end_date = end_date;
            this.start_time = start_time;
            this.end_time = end_time;
            this.recurrence = recurrence;
        }
    }

    public class Partner {
        public String partner_id;
        public String name;
        public String contact_email;

        public Partner(String name) {
            this.partner_id = "org_123";
            this.name = name;
            this.contact_email = "exampler@example.com";
        }
    }

}
