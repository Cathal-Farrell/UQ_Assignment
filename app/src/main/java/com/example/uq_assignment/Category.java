package com.example.uq_assignment;

import java.util.ArrayList;
import java.util.List;

public class Category {
    String name;
    List<Item> items;

    Category(String name) {
        this.name = name;
        this.items = new ArrayList<>();
    }
}
