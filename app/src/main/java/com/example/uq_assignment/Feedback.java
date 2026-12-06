package com.example.uq_assignment;

import com.google.firebase.auth.FirebaseUser;

public class Feedback {

    public String userId;
    public int rating;
    public String comment;

    Feedback(String userId, int rating) {
        this.userId = userId;
        this.rating = rating;
        this.comment = "";
    }

    Feedback(String userId, int rating, String comment) {
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }
}
