package com.example.uq_assignment;


import static android.content.Context.LOCATION_SERVICE;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CustomMapFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CustomMapFragment extends Fragment implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback{

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    FirebaseDatabase database;
    DatabaseReference locRef;
    DatabaseReference eventsRef;
    List<LocationItem> locs;
    List<Item> events;
    EventsAdapter eventsAdapter;
    ValueEventListener locsListener;
    ValueEventListener eventsListener;
    DataSnapshot locsSnapshot;
    DataSnapshot eventsSnapshot;

    SupportMapFragment mf;
    GoogleMap map;

    public CustomMapFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment MapFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static MapFragment newInstance(String param1, String param2) {
        MapFragment fragment = new MapFragment();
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
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        // Write a message to the database
        database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        locRef = database.getReference("locations");
        eventsRef = database.getReference("events");

        locs = new ArrayList<>();
        events = new ArrayList<>();

        // RecyclerView code sampled from https://www.geeksforgeeks.org/android/android-recyclerview/

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);

        // Set LayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Set Adapter
        eventsAdapter = new EventsAdapter(events, (item, position) -> {
            Intent intent = new Intent(requireContext(), EventDetailsActivity.class);
            intent.putExtra("eventId", item.id);
            startActivity(intent);
        });
        recyclerView.setAdapter(eventsAdapter);

        locsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                locsSnapshot = dataSnapshot;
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

        locRef.addValueEventListener(locsListener);
        eventsRef.addValueEventListener(eventsListener);


        // MapFragment is deprecated -> use SupportMapFragment instead
        // Original uses getFragmentManager(), change to getChildFragmentManager() for fragment inside fragment
        mf = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_placeholder);
        if (mf == null) {
            mf = new SupportMapFragment();
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.map_placeholder, mf)
                    .commit();
        }
        mf.getMapAsync(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        locRef.removeEventListener(locsListener);
        eventsRef.removeEventListener(eventsListener);
    }

    private void createList() {
        if (locsSnapshot == null || eventsSnapshot == null) {
            //Toast.makeText(requireContext(),"Data not ready", Toast.LENGTH_LONG).show();
            return;
        }

        locs.clear();

        // Loop through each location
        for (DataSnapshot locData : locsSnapshot.getChildren()) {
            LocationItem location = new LocationItem(
                    locData.child("venue_name").getValue(String.class),
                    locData.child("coordinates").child("lat").getValue(Double.class),
                    locData.child("coordinates").child("lng").getValue(Double.class),
                    locData.child("address").getValue(String.class)
            );

            // Compare every event's location to this location
            for (DataSnapshot eventData : eventsSnapshot.getChildren()) {
                String locationId = eventData.child("location").getValue(String.class);

                Log.d("MatchCheck", "category key=[" + locData.getKey()
                        + "] event=" + eventData.getKey()
                        + " category_id=[" + locationId + "]");

                if (locData.getKey().equals(locationId)) {
                    location.events.add(new Item(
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

            locs.add(location);
            if (map != null) {
                drawMarkers();
            }
        }
        // Toast.makeText(requireContext(),"Data added to category" + categories.get(0).name, Toast.LENGTH_LONG).show();
    }

    public void showMap() {
        // Original uses getFragmentManager(), change to getChildFragmentManager() for fragment inside fragment
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        // Replace whatever is in the fragment_container view with this fragment,
        // and add the transaction to the back stack if needed
        transaction.replace(R.id.map_placeholder, mf);
        //transaction.addToBackStack(null);//this enable us to go back
        // Commit the transaction
        transaction.commit();
    }


    @Override
    public void onMapLoaded() {
        requestPermissions();
    }

    @Override
    public void onMapReady(GoogleMap map) {    // map is ready but not laid out yet
        this.map = map;
        map.setOnMapLoadedCallback(this);

        // Marker click listener adapted from top reply on https://stackoverflow.com/questions/50259675/clickable-google-maps-marker-in-fragment
        map.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                LocationItem loc = (LocationItem) marker.getTag();
                events.clear();
                for (Item event : loc.events) {
                    events.add(event);
                }
                eventsAdapter.notifyDataSetChanged();
                return false;
            }
        });

        drawMarkers();
    }

    private void drawMarkers() {
        map.clear();
        for (LocationItem loc : locs) {
            Marker marker = map.addMarker(new MarkerOptions()
                    .position(new LatLng(loc.lat, loc.lng))
                    .title(loc.name)
                    .snippet(loc.address));
            marker.setTag(loc);
        }
    }

    private void updateMap() {
        double lat = 53.343908;
        double lon = -6.267554;

        LocationManager locationManager = (LocationManager) requireContext().getSystemService(LOCATION_SERVICE);
        try {
            Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (loc != null) {
                lat = loc.getLatitude();
                lon = loc.getLongitude();
            }
        }
        catch (SecurityException ex)
        {
            Toast.makeText(requireContext(), "Location Unavailable, Check App Permissions!", Toast.LENGTH_LONG).show();
            lat = 0;
            lon = 0;
        }

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(lat, lon),8));
    }


    // Permission request code sampled from https://www.geeksforgeeks.org/android/android-how-to-request-permissions-in-android-application/

    // Unique request code for permission request
    private static final int PERMISSION_REQUEST_CODE = 123;

    // Function to check and request necessary permissions
    private void requestPermissions() {

        // List of permissions the app may need
        String[] permissions = {
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
        };

        List<String> permissionsToRequest = new ArrayList<>();

        // Filter out the permissions that are not yet granted
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(requireContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }

        // If there are permissions that need to
        // be requested, ask the user for them
        if (!permissionsToRequest.isEmpty()) {
            requestPermissions(
                permissionsToRequest.toArray(new String[0]), // Convert list to array
                PERMISSION_REQUEST_CODE // Pass the request code
            );
        } else {
            // All permissions are already granted
            Toast.makeText(requireContext(), "All permissions already granted", Toast.LENGTH_SHORT).show();
            updateMap();
        }
    }

    // Callback function that handles the
    // result of the permission request
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            List<String> deniedPermissions = new ArrayList<>();

            // Check which permissions were denied
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    deniedPermissions.add(permissions[i]);
                }
            }

            if (deniedPermissions.isEmpty()) {

                // All permissions granted
                Toast.makeText(requireContext(), "All permissions granted", Toast.LENGTH_SHORT).show();
            } else {

                // Some permissions were denied, show them in a Toast
                Toast.makeText(requireContext(), "Permissions denied: " + deniedPermissions, Toast.LENGTH_LONG).show();
            }
        }

        updateMap();
    }
}