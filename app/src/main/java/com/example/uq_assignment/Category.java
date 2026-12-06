package com.example.uq_assignment;

import java.util.ArrayList;
import java.util.List;

public class Category {
    String id;
    String name;
    List<Item> items;

    Category(String name) {
        this.name = name;
        this.items = new ArrayList<>();
    }

    Category(String name, String id) {
        this.name = name;
        this.id = id;
        this.items = new ArrayList<>();
    }

    @Override
    public String toString() {
        return name;
    }
}
