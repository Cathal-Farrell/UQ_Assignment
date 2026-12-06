package com.example.uq_assignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class EventDetailsActivity extends AppCompatActivity {

    DatabaseReference eventsRef;
    DataSnapshot eventsSnapshot;
    DatabaseReference locsRef;
    DataSnapshot locsSnapshot;
    DatabaseReference categoriesRef;
    DataSnapshot categoriesSnapshot;

    String eventId, locId, categoryId;
    String title, desc, category, partnerOrganisation,
            startDate, endDate, startTime, endTime,
            recurrence, location;

    int capacity;

    boolean isFree;

    List<String> accessibility;

    TextView tvTitle, tvDesc, tvCategory, tvPartner,
            tvDate, tvTime, tvRecurrence, tvLocation,
            tvCapacity, tvFree, tvAccessibility;

    Button btnAddToCalendar, btnFeedback;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Access database
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        categoriesRef = database.getReference("categories");
        eventsRef = database.getReference("events");
        locsRef = database.getReference("locations");

        tvTitle = findViewById(R.id.tvTitle);
        tvDesc = findViewById(R.id.tvDesc);
        tvCategory = findViewById(R.id.tvCategory);
        tvPartner = findViewById(R.id.tvPartner);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvRecurrence = findViewById(R.id.tvRecurrence);
        tvLocation = findViewById(R.id.tvLocation);
        tvCapacity = findViewById(R.id.tvCapacity);
        tvFree = findViewById(R.id.tvFree);
        tvAccessibility = findViewById(R.id.tvAccessibility);

        btnAddToCalendar = findViewById(R.id.btnAddToCalendar);
        btnFeedback = findViewById(R.id.btnFeedback);

        eventId = getIntent().getStringExtra("eventId");

        ValueEventListener eventsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                locId = dataSnapshot.child("location").getValue(String.class);
                categoryId = dataSnapshot.child("category").getValue(String.class);

                title = dataSnapshot.child("title").getValue(String.class);
                desc = dataSnapshot.child("description").getValue(String.class);
                partnerOrganisation = dataSnapshot.child("partner_organisation").child("name").getValue(String.class);
                startDate = dataSnapshot.child("datetime").child("start_date").getValue(String.class);
                endDate = dataSnapshot.child("datetime").child("end_date").getValue(String.class);
                startTime = dataSnapshot.child("datetime").child("start_time").getValue(String.class);
                endTime = dataSnapshot.child("datetime").child("end_time").getValue(String.class);
                recurrence = dataSnapshot.child("datetime").child("recurrence").getValue(String.class);
                capacity = dataSnapshot.child("capacity").getValue(Integer.class);
                isFree = dataSnapshot.child("is_free").getValue(Boolean.class);

                tvTitle.setText(title);
                tvDesc.setText(desc);
                tvPartner.setText(partnerOrganisation);
                tvDate.setText(startDate + " - " + endDate);
                tvTime.setText(startTime + " - " + endTime);
                tvRecurrence.setText(recurrence);
                tvCapacity.setText(String.valueOf(capacity));
                tvFree.setVisibility(isFree ? View.VISIBLE : View.GONE);

                accessibility = new ArrayList<>();
                for (DataSnapshot a : dataSnapshot.child("accessibility").getChildren()) {
                    accessibility.add(a.getValue(String.class));
                }
                if (accessibility.size() > 0) {
                    tvAccessibility.setText("Accessibility: " + String.join(", ", accessibility));
                } else {
                    tvAccessibility.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EventDetailsActivity.this, "Events failed", Toast.LENGTH_LONG).show();
            }
        };

        eventsRef.child(eventId).addValueEventListener(eventsListener);

        ValueEventListener locsListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot locData : snapshot.getChildren()) {
                    if (locData.getKey().equals(locId)) {
                        location = locData.child("venue_name").getValue(String.class);
                        tvLocation.setText(location);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EventDetailsActivity.this, "Locations failed", Toast.LENGTH_LONG).show();
            }
        };

        locsRef.addValueEventListener(locsListener);

        ValueEventListener categoriesListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot categoryData : snapshot.getChildren()) {
                    if (categoryData.getKey().equals(categoryId)) {
                        category = categoryData.child("categorie_name").getValue(String.class);
                        tvCategory.setText(category);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EventDetailsActivity.this, "Categories failed", Toast.LENGTH_LONG).show();
            }
        };

        categoriesRef.addValueEventListener(categoriesListener);
    }

    public void addToCalendar(View view) {
        // Turn dates back into total seconds
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        try {
            Date start = dateTimeFormat.parse(startDate + " " + startTime);
            Date end = dateTimeFormat.parse(endDate + " " + endTime);

            // Add to calendar sampled from https://stackoverflow.com/questions/3721963/how-to-add-calendar-events-in-android
            Calendar cal = Calendar.getInstance();
            Intent intent = new Intent(Intent.ACTION_EDIT);
            intent.setType("vnd.android.cursor.item/event");
            intent.putExtra("beginTime", start.getTime());
            intent.putExtra("allDay", false);
            intent.putExtra("rrule", "FREQ=" + recurrence);
            intent.putExtra("endTime", end.getTime());
            intent.putExtra("title", title);
            startActivity(intent);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public void giveFeedback(View view) {
        Intent intent = new Intent(EventDetailsActivity.this, FeedbackActivity.class);
        intent.putExtra("eventId", eventId);
        intent.putExtra("eventTitle", title);
        startActivity(intent);
    }
}