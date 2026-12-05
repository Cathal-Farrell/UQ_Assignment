package com.example.uq_assignment;

import java.util.ArrayList;
import java.util.List;

public class LocationItem {
    String name;
    double lat;
    double lng;
    String address;
    List<Item> events;

    LocationItem(String name, double lat, double lng, String address) {
        this.name = name;
        this.lat = lat;
        this.lng = lng;
        this.address = address;
        events = new ArrayList<>();
    }
}
