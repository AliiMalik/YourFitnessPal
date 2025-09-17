package com.example.yourfitnesspal;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class SettingsFragment extends Fragment {

    private MaterialCardView cardSetCalories, cardUpdateAccount, cardLogout, cardContactSupport, cardSubscribe, cardSetSteps;
    private DatabaseReference userRef;
    private String uid;

    public SettingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        cardSetCalories = view.findViewById(R.id.card_set_maintenance);
        cardSetSteps = view.findViewById(R.id.card_set_steps);
        cardUpdateAccount = view.findViewById(R.id.card_update_account);
        cardLogout = view.findViewById(R.id.card_logout);
        cardContactSupport = view.findViewById(R.id.card_contact_support);
        cardSubscribe = view.findViewById(R.id.card_subscribe_newsletter);

        uid = FirebaseAuth.getInstance().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        cardSetCalories.setOnClickListener(v -> showSetCaloriesDialog());
        cardUpdateAccount.setOnClickListener(v -> showUpdateAccountDialog());
        cardSetSteps.setOnClickListener(v -> showStepDialog());
        cardSubscribe.setOnClickListener(v ->
                Toast.makeText(getContext(), "Subscribed to Newsletter", Toast.LENGTH_SHORT).show());

        cardContactSupport.setOnClickListener(v ->
                Toast.makeText(getContext(), "Contact Support", Toast.LENGTH_SHORT).show());

        cardLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getActivity(), SignIn.class));
            getActivity().finish();
        });

        return view;
    }

    private void showStepDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Set Step Count & Goal");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText inputStepCount = new EditText(getContext());
        inputStepCount.setHint("Current Step Count");
        inputStepCount.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputStepCount);

        EditText inputStepGoal = new EditText(getContext());
        inputStepGoal.setHint("Daily Step Goal");
        inputStepGoal.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputStepGoal);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Long stepCount = snapshot.child("stepCount").getValue(Long.class);
                Long stepGoal = snapshot.child("stepGoal").getValue(Long.class);

                if (stepCount != null)
                    inputStepCount.setText(String.valueOf(stepCount));
                if (stepGoal != null)
                    inputStepGoal.setText(String.valueOf(stepGoal));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load step data", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String countStr = inputStepCount.getText().toString().trim();
            String goalStr = inputStepGoal.getText().toString().trim();

            if (!countStr.isEmpty() && !goalStr.isEmpty()) {
                int count = Integer.parseInt(countStr);
                int goal = Integer.parseInt(goalStr);

                userRef.child("stepCount").setValue(count);
                userRef.child("stepGoal").setValue(goal);

                Toast.makeText(getContext(), "Steps updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Both fields required", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }


    private void showSetCaloriesDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Set Maintenance Calories");

        final EditText input = new EditText(getContext());
        input.setHint("Enter new daily calorie goal");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newCal = input.getText().toString().trim();
            if (!newCal.isEmpty()) {
                int cal = Integer.parseInt(newCal);
                userRef.child("maintenanceCalories").setValue(cal)
                        .addOnSuccessListener(unused ->
                                Toast.makeText(getContext(), "Updated!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(getContext(), "Failed to update", Toast.LENGTH_SHORT).show());
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showUpdateAccountDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_update_account, null);
        EditText etUsername = dialogView.findViewById(R.id.et_username);
        Spinner spinnerGoal = dialogView.findViewById(R.id.spinner_goal);
        Spinner spinnerLevel = dialogView.findViewById(R.id.spinner_level);

        ArrayAdapter<CharSequence> goalAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.goal_types, android.R.layout.simple_spinner_item);
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(goalAdapter);

        ArrayAdapter<CharSequence> levelAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.fitness_levels, android.R.layout.simple_spinner_item);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Update Account Info");
        builder.setView(dialogView);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String name = etUsername.getText().toString().trim();
            String goal = spinnerGoal.getSelectedItem().toString();
            String level = spinnerLevel.getSelectedItem().toString();

            if (!name.isEmpty()) userRef.child("username").setValue(name);
            userRef.child("goalType").setValue(goal);
            userRef.child("fitnessLevel").setValue(level);

            Toast.makeText(getContext(), "Account info updated", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
