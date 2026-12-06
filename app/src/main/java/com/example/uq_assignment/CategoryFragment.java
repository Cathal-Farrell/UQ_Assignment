package com.example.uq_assignment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CategoryFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CategoryFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;


    FirebaseDatabase database;
    DatabaseReference categoriesRef;
    DatabaseReference eventsRef;
    List<Category> categories;
    DataSnapshot categoriesSnapshot;
    DataSnapshot eventsSnapshot;
    ValueEventListener categoriesListener;
    ValueEventListener eventsListener;
    ExpandableListAdapter adapter;

    public CategoryFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CategoryFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CategoryFragment newInstance(String param1, String param2) {
        CategoryFragment fragment = new CategoryFragment();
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
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // ExpandableList code sampled from https://www.w3reference.com/blog/android-expandablelistview-example-tutorial/
        // Original was in Kotlin, I translated to Java

        // Access database
        database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        categoriesRef = database.getReference("categories");
        eventsRef = database.getReference("events");

        // 1. Create data
        categories = new ArrayList<>();

        // 2. Initialize adapter
        adapter = new ExpandableListAdapter(this.getContext(), categories);

        // 3. Set adapter to ExpandableListView
        ExpandableListView listView = view.findViewById(R.id.expandableListView);
        listView.setAdapter(adapter);
        // Remove default arrow on text
        listView.setGroupIndicator(null);

        listView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                Item item = (Item) adapter.getChild(groupPosition, childPosition);

                Intent intent = new Intent(requireContext(), EventDetailsActivity.class);
                intent.putExtra("eventId", item.id);
                startActivity(intent);
                return true;
            }
        });

        categoriesListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                categoriesSnapshot = dataSnapshot;
                createList();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        };

        eventsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                eventsSnapshot = dataSnapshot;
                createList();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };

        categoriesRef.addValueEventListener(categoriesListener);
        eventsRef.addValueEventListener(eventsListener);


    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        categoriesRef.removeEventListener(categoriesListener);
        eventsRef.removeEventListener(eventsListener);
    }

    private void createList() {
        if (categoriesSnapshot == null || eventsSnapshot == null) {
            //Toast.makeText(requireContext(),"Data not ready", Toast.LENGTH_LONG).show();
            return;
        }

        categories.clear();

        // Loop through each category
        for (DataSnapshot categoryData : categoriesSnapshot.getChildren()) {
            Category category = new Category(categoryData.child("categorie_name").getValue(String.class));

            // Compare every event's category to this category
            for (DataSnapshot eventData : eventsSnapshot.getChildren()) {
                String categoryId = eventData.child("category").getValue(String.class);

                Log.d("MatchCheck", "category key=[" + categoryData.getKey()
                        + "] event=" + eventData.getKey()
                        + " category_id=[" + categoryId + "]");

                if (categoryData.getKey().equals(categoryId)) {
                    category.items.add(new Item(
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

            categories.add(category);
            adapter.notifyDataSetChanged();
        }
        // Toast.makeText(requireContext(),"Data added to category" + categories.get(0).name, Toast.LENGTH_LONG).show();
    }
}