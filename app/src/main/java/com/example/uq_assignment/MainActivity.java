package com.example.uq_assignment;

import static android.service.controls.ControlsProviderService.TAG;
import static com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    FirebaseDatabase database;
    DatabaseReference myRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav_bar);

        // Set Home selected
        bottomNavigationView.setSelectedItemId(R.id.category);

        replaceFragment(new CategoryFragment());

        // Perform item selected listener
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                int itemId = item.getItemId();
                if (itemId == R.id.category) {
                    replaceFragment(new CategoryFragment());
                    return true;
                } else if (itemId == R.id.map) {
                    replaceFragment(new CustomMapFragment());
                    return true;
                } else if (itemId == R.id.calendar) {
                    replaceFragment(new CalendarFragment());
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        Button adminButton = findViewById(R.id.adminButton);
        adminButton.setVisibility(View.GONE);

        FirebaseUser user = mAuth .getCurrentUser();
        if (user == null) {return;}

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://uq-assignment-default-rtdb.europe-west1.firebasedatabase.app/");
        DatabaseReference adminsRef = database.getReference("admins");

        ValueEventListener adminsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot adminData : snapshot.getChildren()) {
                    if (adminData.getKey().equals(user.getUid())) {
                        adminButton.setVisibility(View.VISIBLE);
                    }
                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        adminsRef.addValueEventListener(adminsListener);
    }

    private  void replaceFragment (Fragment fragment){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        //replace the fragment in the container with the new fragment
        transaction.replace(R.id.place_holder, fragment);
        transaction.commit();
    }

    public void login(View v)
    {
        FirebaseUser user = mAuth.getInstance().getCurrentUser();
        Intent i = new Intent(this,AuthActivity.class);
        startActivity(i);
    }

    public void addEventClick(View view) {
        startActivity(new Intent(this, AddEventActivity.class));
    }
}