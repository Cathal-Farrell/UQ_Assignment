package com.example.uq_assignment;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends AppCompatActivity {

    private static final String TAG = "EmailPasswordAuth";

    // 1. Declare the FirebaseAuth instance
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        // 2. Initialize the FirebaseAuth instance
        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    public void onStart() {
        super.onStart();

    }

    /**
     * Method to register a brand new user.
     * Attach this to your "Sign Up" button click listener.
     */
    private void registerNewUser(String email, String password) {
        if (!validateForm(email, password)) return;

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign up success, update UI with the signed-in user's information
                        Log.d(TAG, "createUserWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        goToMainActivity(user);
                    } else {
                        // If sign up fails, display a message to the user.
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(AuthActivity.this, "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Method to sign in an existing user.
     * Attach this to your "Login" button click listener.
     */
    private void signInExistingUser(String email, String password) {
        if (!validateForm(email, password)) return;

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.d(TAG, "signInWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        goToMainActivity(user);
                    } else {
                        // If sign in fails, display a message to the user.
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(AuthActivity.this, "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Helper method to sign out the user.
     */
    private void signOut() {
        mAuth.signOut();
        // Update your UI to show login fields again
    }

    /**
     * Basic validation helper to prevent sending empty network requests
     */
    private boolean validateForm(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Email is required.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void goToMainActivity(FirebaseUser user) {
        if (user != null) {
            Toast.makeText(this, "Welcome " + user.getEmail(), Toast.LENGTH_SHORT).show();
            // Intent intent = new Intent(AuthActivity.this, MainActivity.class);
            // startActivity(intent);
            // finish();

            Intent i = new Intent(this,MainActivity.class);
            startActivity(i);
        }
    }

    public void loginClick(View v)
    {
        String email = ((EditText)findViewById(R.id.editText1)).getText().toString();
        String password = ((EditText)findViewById(R.id.editText2)).getText().toString();
        signInExistingUser(email,password);

    }

    public void registerClick(View v)
    {
        String email = ((EditText)findViewById(R.id.editText1)).getText().toString();
        String password = ((EditText)findViewById(R.id.editText2)).getText().toString();
        registerNewUser(email,password);


    }

    public void logoutClick(View view) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
        }
        else {
            Toast.makeText(this, "User logged out", Toast.LENGTH_LONG).show();
            mAuth.signOut();
        }
    }

    public void addEventClick(View view) {
        startActivity(new Intent(this, AddEventActivity.class));
    }
}