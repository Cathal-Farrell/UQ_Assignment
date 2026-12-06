package com.example.uq_assignment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FeedbackActivity extends AppCompatActivity {

    String eventId;
    String eventTitle;

    TextView tvEventName;
    EditText editRating;
    EditText editComment;
    Button buttonSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        eventId = getIntent().getStringExtra("eventId");
        eventTitle = getIntent().getStringExtra("eventTitle");

        tvEventName = findViewById(R.id.tvEventName);
        editRating = findViewById(R.id.editRating);
        editComment = findViewById(R.id.editComment);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        tvEventName.setText(eventTitle);
    }

    // Sending to database code sampled from https://www.geeksforgeeks.org/android/firebase-realtime-database-with-operations-in-android-with-examples/
    public void submitFeedback(View view) {
        int rating = Integer.parseInt(String.valueOf(editRating.getText()));
        String comment = String.valueOf(editComment.getText());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
            return;
        }

        Feedback feedback = new Feedback(user.getUid(), rating, comment);

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        DatabaseReference feedbackRef = database.getReference("feedback");
        DatabaseReference newEntry = feedbackRef.child(eventId).push();
        newEntry.setValue(feedback);

        finish();
    }
}