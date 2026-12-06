package com.example.uq_assignment;

public class Item {
    String id;
    String title;
    String desc;
    String startDate;
    String endDate;
    String startTime;
    String endTime;


    Item(String id, String title, String desc, String startDate, String endDate, String startTime, String endTime) {
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
