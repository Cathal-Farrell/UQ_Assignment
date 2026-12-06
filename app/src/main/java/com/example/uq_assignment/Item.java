package com.example.uq_assignment;

import java.util.List;

public class Item {
    String id;
    String title;
    String desc;
    String startDate;
    String endDate;
    String startTime;
    String endTime;
    String recurrence;
    String partner;
    int capacity;
    List<String> accessibilities;
    LocationItem location;
    Category category;
    boolean isFree;



    Item(String id, String title, String desc, String startDate, String endDate, String startTime, String endTime) {
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Item(String title, String desc, String startDate, String endDate, String startTime, String endTime, String recurrence, String partner, int capacity, List<String> accessibilities, LocationItem location, Category category, boolean isFree) {
        this.title = title;
        this.desc = desc;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.recurrence = recurrence;
        this.partner = partner;
        this.capacity = capacity;
        this.accessibilities = accessibilities;
        this.location = location;
        this.category = category;
        this.isFree = isFree;
    }
}
