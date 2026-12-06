package com.example.uq_assignment;

import java.util.ArrayList;
import java.util.List;

public class LocationItem {
    String id;
    String name;
    double lat;
    double lng;
    String address;
    String area;
    String eircode;
    List<Item> events;

    LocationItem(String name, double lat, double lng, String address) {
        this.name = name;
        this.lat = lat;
        this.lng = lng;
        this.address = address;
        events = new ArrayList<>();
    }

    LocationItem(String name, String id) {
        this.name = name;
        this.id = id;
        events = new ArrayList<>();
    }

    @Override
    public String toString() {
        return name;
    }
}
