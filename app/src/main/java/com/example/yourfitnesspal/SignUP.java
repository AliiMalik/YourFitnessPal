package com.example.yourfitnesspal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.yourfitnesspal.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignUP extends AppCompatActivity {

    private EditText emailField, passwordField, usernameField;
    private Button signUpButton;
    private TextView signin;
    private TextView signinTwo;

    private FirebaseAuth auth;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        emailField = findViewById(R.id.signup_email);
        passwordField = findViewById(R.id.signup_password);
        usernameField = findViewById(R.id.signup_name);
        signUpButton = findViewById(R.id.signup_button);
        signin = findViewById(R.id.signin_link);
        signinTwo = findViewById(R.id.signin_linktwo);

        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        signUpButton.setOnClickListener(v -> {
            String email = emailField.getText().toString();
            String password = passwordField.getText().toString();
            String username = usernameField.getText().toString();

            if (email.isEmpty() || password.isEmpty() || username.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String uid = auth.getCurrentUser().getUid();

                            User user = new User(uid, username, email, "Lose Weight", "Beginner", 2000, 0);
                            user.setNotes("");

                            dbRef.child(uid).setValue(user)
                                    .addOnCompleteListener(dbTask -> {
                                        if (dbTask.isSuccessful()) {
                                            Toast.makeText(this, "Sign up successful", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(this, dashboard.class));
                                            finish();
                                        } else {
                                            Toast.makeText(this, "Failed to save user", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        } else {
                            Toast.makeText(this, "Sign up failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUP.this, SignIn.class);
                startActivity(intent);
            }
        });

        signinTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUP.this, SignIn.class);
                startActivity(intent);
            }
        });



    }
}
