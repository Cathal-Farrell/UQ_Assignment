package com.example.uq_assignment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CalendarFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CalendarFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    FirebaseDatabase database;
    int currDate;
    List<Item> events;
    DatabaseReference eventsRef;
    DataSnapshot eventsSnapshot;
    ValueEventListener eventsListener;
    EventsAdapter adapter;
    TextView text;
    ValueEventListener listener;

    public CalendarFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CalendarFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CalendarFragment newInstance(String param1, String param2) {
        CalendarFragment fragment = new CalendarFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        // Get current data sampled from https://www.geeksforgeeks.org/android/how-to-get-current-time-and-date-in-android/
        DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        currDate = Integer.parseInt(dateFormat.format(new Date()));


        // Write a message to the database
        database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        eventsRef = database.getReference("events");

        events = new ArrayList<>();

        eventsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                eventsSnapshot = dataSnapshot;
                createList();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        };

        eventsRef.addValueEventListener(eventsListener);

        // Calendar code sampled from https://www.geeksforgeeks.org/android/android-creating-a-calendar-view-app/
        CalendarView calendar = view.findViewById(R.id.calendarView);

        calendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                currDate = year*10000 + (month+1)*100 + dayOfMonth;
                createList();
            }
        });


        // RecyclerView code sampled from https://www.geeksforgeeks.org/android/android-recyclerview/

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);

        // Set LayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Set Adapter
        adapter = new EventsAdapter(events, (item, position) -> {
            Intent intent = new Intent(requireContext(), EventDetailsActivity.class);
            intent.putExtra("eventId", item.id);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        eventsRef.removeEventListener(eventsListener);
    }

    private void createList() {
        if (eventsSnapshot == null) {
            // Toast.makeText(requireContext(),"Data not ready", Toast.LENGTH_LONG).show();
            return;
        }

        events.clear();

        // Loop through each event
        for (DataSnapshot eventData : eventsSnapshot.getChildren()) {

            // Get event start and end date, break into year, month, day
            String eventStart = eventData.child("datetime").child("start_date").getValue(String.class);
            String eventEnd = eventData.child("datetime").child("end_date").getValue(String.class);

            String[] eventStartSplit = eventStart.split("-");
            String[] eventEndSplit = eventEnd.split("-");

            int eventStartNum = Integer.parseInt(eventStartSplit[0])*10000 + Integer.parseInt(eventStartSplit[1])*100+Integer.parseInt(eventStartSplit[2]);
            int eventEndNum = Integer.parseInt(eventEndSplit[0])*10000 + Integer.parseInt(eventEndSplit[1])*100+Integer.parseInt(eventEndSplit[2]);

            // Compare every event's start and end date to currently selected
            if (currDate >= eventStartNum && currDate <= eventEndNum) {
                events.add(new Item(
                        eventData.getKey(),
                        eventData.child("title").getValue(String.class),
                        eventData.child("description").getValue(String.class),
                        eventData.child("datetime").child("start_date").getValue(String.class),
                        eventData.child("datetime").child("end_date").getValue(String.class),
                        eventData.child("datetime").child("start_time").getValue(String.class),
                        eventData.child("datetime").child("end_time").getValue(String.class)
                ));
            }

        }
        if (events.size() > 0) {
            //Toast.makeText(requireContext(), "Data added to events" + events.get(0).title, Toast.LENGTH_LONG).show();
        }

        adapter.notifyDataSetChanged();
    }
}