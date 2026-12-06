package com.example.uq_assignment;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener{

    EditText editTitle, editDescription, editPartner, editCapacity,
            editAccessibility, editStartDate, editEndDate, editStartTime, editEndTime;
    Spinner spinLocation, spinCategory, spinRecurrence;
    Switch isFreeSwitch;
    List<LocationItem> locations;
    List<Category> categories;
    ArrayAdapter<LocationItem> adLocation;
    ArrayAdapter<Category> adCategory;
    ArrayAdapter<String> adRecurrence;

    // Create array of Strings and store the recurrence options
    private String[] recurrence = {"none", "daily", "weekly", "monthly", "yearly"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Access database
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        DatabaseReference categoriesRef = database.getReference("categories");
        DatabaseReference locsRef = database.getReference("locations");

        categories = new ArrayList<>();
        locations = new ArrayList<>();

        ValueEventListener categoriesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categories.clear();
                for (DataSnapshot categoryData : snapshot.getChildren()) {
                    categories.add(new Category(
                            categoryData.child("categorie_name").getValue(String.class),
                            categoryData.getKey()
                    ));
                }
                adCategory.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        ValueEventListener locsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                locations.clear();
                for (DataSnapshot locsData : snapshot.getChildren()) {
                    locations.add(new LocationItem(
                            locsData.child("venue_name").getValue(String.class),
                            locsData.getKey()
                    ));
                }
                adLocation.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        categoriesRef.addValueEventListener(categoriesListener);
        locsRef.addValueEventListener(locsListener);


        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        editPartner = findViewById(R.id.editPartner);
        editCapacity = findViewById(R.id.editCapacity);
        editAccessibility = findViewById(R.id.editAccessibility);
        editStartDate = findViewById(R.id.editStartDate);
        editEndDate = findViewById(R.id.editEndDate);
        editStartTime = findViewById(R.id.editStartTime);
        editEndTime = findViewById(R.id.editEndTime);
        isFreeSwitch = findViewById(R.id.isFreeSwitch);

        editStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();

                // DatePickerDialog from https://developer.android.com/reference/kotlin/android/app/DatePickerDialog
                // and OnDateSetListener from https://developer.android.com/reference/kotlin/android/app/DatePickerDialog.OnDateSetListener
                new DatePickerDialog(
                        AddEventActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                                c.set(year, month, dayOfMonth);
                                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                editStartDate.setText(dateFormat.format(c.getTime()));
                            }
                        },
                        c.get(Calendar.YEAR),
                        c.get(Calendar.MONTH),
                        c.get(Calendar.DAY_OF_MONTH)
                ).show();
            }
        });

        editEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();

                // DatePickerDialog from https://developer.android.com/reference/kotlin/android/app/DatePickerDialog
                // and OnDateSetListener from https://developer.android.com/reference/kotlin/android/app/DatePickerDialog.OnDateSetListener
                new DatePickerDialog(
                        AddEventActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                                c.set(year, month, dayOfMonth);
                                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                editEndDate.setText(dateFormat.format(c.getTime()));
                            }
                        },
                        c.get(Calendar.YEAR),
                        c.get(Calendar.MONTH),
                        c.get(Calendar.DAY_OF_MONTH)
                ).show();
            }
        });

        editStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();

                // TimePickerDialog from https://developer.android.com/reference/kotlin/android/app/TimePickerDialog
                // and OnTimeSetListener from https://developer.android.com/reference/kotlin/android/app/TimePickerDialog.OnTimeSetListener
                new TimePickerDialog(
                        AddEventActivity.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hour, int minute) {
                                c.set(Calendar.HOUR_OF_DAY, hour);
                                c.set(Calendar.MINUTE, minute);
                                DateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                                editStartTime.setText(dateFormat.format(c.getTime()));
                            }
                        },
                        c.get(Calendar.HOUR_OF_DAY),
                        c.get(Calendar.MINUTE),
                        true
                ).show();
            }
        });

        editEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();

                // TimePickerDialog from https://developer.android.com/reference/kotlin/android/app/TimePickerDialog
                // and OnTimeSetListener from https://developer.android.com/reference/kotlin/android/app/TimePickerDialog.OnTimeSetListener
                new TimePickerDialog(
                        AddEventActivity.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hour, int minute) {
                                c.set(Calendar.HOUR_OF_DAY, hour);
                                c.set(Calendar.MINUTE, minute);
                                DateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                                editEndTime.setText(dateFormat.format(c.getTime()));
                            }
                        },
                        c.get(Calendar.HOUR_OF_DAY),
                        c.get(Calendar.MINUTE),
                        true
                ).show();
            }
        });



        // Spinner code sampled from https://www.geeksforgeeks.org/android/spinner-in-android-with-example/

        // Take the instance of Spinner and apply OnItemSelectedListener on it
        spinLocation = findViewById(R.id.spinnerLocation);
        spinLocation.setOnItemSelectedListener(this);

        spinCategory = findViewById(R.id.spinnerCategory);
        spinCategory.setOnItemSelectedListener(this);

        spinRecurrence = findViewById(R.id.spinnerRecurrence);
        spinRecurrence.setOnItemSelectedListener(this);

        // Create the instance of ArrayAdapter having the list of courses
        adLocation = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                locations
        );

        adCategory = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adRecurrence = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                recurrence
        );

        // Set simple layout resource file for each item of spinner
        adLocation.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adCategory.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adRecurrence.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the ArrayAdapter (ad) data on the Spinner which binds data to spinner
        spinLocation.setAdapter(adLocation);
        spinCategory.setAdapter(adCategory);
        spinRecurrence.setAdapter(adRecurrence);
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    public void submitEvent(View view) {
        String title = editTitle.getText().toString();
        String description = editDescription.getText().toString();
        String partner = editPartner.getText().toString();
        String startDate = editStartDate.getText().toString();
        String endDate = editEndDate.getText().toString();
        String startTime = editStartTime.getText().toString();
        String endTime = editEndTime.getText().toString();
        String capacityString = editCapacity.getText().toString();
        String accessibility = editAccessibility.getText().toString();

        if (title.isEmpty() || description.isEmpty() || partner.isEmpty() || capacityString.isEmpty() ||
                startDate.isEmpty() || endDate.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            return;
        }

        int capacity = Integer.parseInt(capacityString);

        List<String> accessibilities = new ArrayList<>();
        for (String option : accessibility.split(", ")) {
            accessibilities.add(option);
        }

        LocationItem location = (LocationItem) spinLocation.getSelectedItem();
        Category category = (Category) spinCategory.getSelectedItem();
        String recurrence = spinRecurrence.getSelectedItem().toString();

        boolean isFree = isFreeSwitch.isChecked();

        ItemData event = new ItemData(title, description, startDate, endDate, startTime, endTime, recurrence, partner, capacity, accessibilities, location.id, category.id, isFree);

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        DatabaseReference feedbackRef = database.getReference("events");
        DatabaseReference newEntry = feedbackRef.push();
        newEntry.setValue(event);

        finish();
    }
}