package com.example.yourfitnesspal;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class HomeFragment extends Fragment {

    private TextView usernameText, goalText, accountText, quoteText, remainingText;
    private TextView stepCountText, stepGoalText;
    private ProgressBar stepProgress;
    private Button btnAddCalories;

    private DatabaseReference userRef;
    private FirebaseAuth auth;

    private long maintenanceCalories = 0;
    private long consumedCalories = 0;

    private final String[] quotes = {
            "“The pain you feel today will be the strength you feel tomorrow.”",
            "“Fitness is not about being better than someone else. It's about being better than you used to be.”",
            "“Don’t limit your challenges. Challenge your limits.”",
            "“Take care of your body. It’s the only place you have to live.”",
            "“Push yourself because no one else is going to do it for you.”",
            "“It’s not about having time. It’s about making time.”",
            "“Small progress is still progress.”",
            "“The body achieves what the mind believes.”",
            "“Success starts with self-discipline.”",
            "“Strive for progress, not perfection.”"
    };

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Bind UI
        usernameText = view.findViewById(R.id.dashboard_username);
        goalText = view.findViewById(R.id.dashboard_goal);
        accountText = view.findViewById(R.id.dashboard_account);
        quoteText = view.findViewById(R.id.tv_quote_text);
        remainingText = view.findViewById(R.id.dashboard_remaining);
        btnAddCalories = view.findViewById(R.id.btn_add_calories);

        stepCountText = view.findViewById(R.id.step_count);
        stepGoalText = view.findViewById(R.id.stepgoal);
        stepProgress = view.findViewById(R.id.step_progress);

        // Firebase
        auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        // Fetch user data
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String username = snapshot.child("username").getValue(String.class);
                    Long cal = snapshot.child("maintenanceCalories").getValue(Long.class);
                    Long consumed = snapshot.child("caloriesConsumed").getValue(Long.class);

                    if (username != null) usernameText.setText(username);
                    if (cal != null) maintenanceCalories = cal;
                    if (consumed != null) consumedCalories = consumed;
                    else consumedCalories = 0;

                    long remaining = maintenanceCalories - consumedCalories;
                    goalText.setText("Daily goal: " + maintenanceCalories + " Cal's");
                    remainingText.setText(remaining + " Cal's");
                    accountText.setText("Account No. " + uid.substring(0, 6));

                    // Step count and goal
                    Long stepCount = snapshot.child("stepCount").getValue(Long.class);
                    Long stepGoal = snapshot.child("stepGoal").getValue(Long.class);

                    if (stepCount != null && stepGoal != null) {
                        stepCountText.setText(String.valueOf(stepCount));
                        stepGoalText.setText("Goal: " + stepGoal + " steps");
                        stepProgress.setMax(stepGoal.intValue());
                        stepProgress.setProgress(stepCount.intValue());
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });

        // Quote of the day
        long currentTimeMillis = System.currentTimeMillis();
        long daysSinceEpoch = TimeUnit.MILLISECONDS.toDays(currentTimeMillis);
        int quoteIndex = (int) (daysSinceEpoch % quotes.length);
        quoteText.setText(quotes[quoteIndex]);

        // Button: Log Calories
        btnAddCalories.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Log Calories Consumed");

            final EditText input = new EditText(getContext());
            input.setHint("Enter calories");
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            builder.setView(input);

            builder.setPositiveButton("Add", (dialog, which) -> {
                String entered = input.getText().toString().trim();
                if (!entered.isEmpty()) {
                    long newCalories = Long.parseLong(entered);
                    long updated = consumedCalories + newCalories;

                    userRef.child("caloriesConsumed").setValue(updated)
                            .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Calories Logged!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to log", Toast.LENGTH_SHORT).show());
                }
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });

        // "Your Plan" logic
        CardView cardExercisePlan = view.findViewById(R.id.card_exercise_plan);
        cardExercisePlan.setOnClickListener(v -> {
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String goalType = snapshot.child("goalType").getValue(String.class);
                        String fitnessLevel = snapshot.child("fitnessLevel").getValue(String.class);

                        List<String> exercises = new ArrayList<>();
                        if (snapshot.child("exercises").exists()) {
                            for (DataSnapshot exSnap : snapshot.child("exercises").getChildren()) {
                                String ex = exSnap.getValue(String.class);
                                if (ex != null) exercises.add(ex);
                            }
                        }

                        StringBuilder plan = new StringBuilder();
                        plan.append("Goal: ").append(goalType).append("\n");
                        plan.append("Fitness Level: ").append(fitnessLevel).append("\n\n");
                        plan.append("Recommended Exercises:\n");

                        if (exercises.isEmpty()) {
                            plan.append("• Start by adding some exercises in the Exercise tab.");
                        } else {
                            for (String ex : exercises) {
                                plan.append("• ").append(adaptExerciseSuggestion(ex, goalType, fitnessLevel)).append("\n");
                            }
                        }

                        new AlertDialog.Builder(getContext())
                                .setTitle("Your Personalized Plan")
                                .setMessage(plan.toString())
                                .setPositiveButton("OK", null)
                                .show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getContext(), "Failed to fetch plan", Toast.LENGTH_SHORT).show();
                }
            });
        });

        return view;
    }

    private String adaptExerciseSuggestion(String exercise, String goalType, String fitnessLevel) {
        if (goalType == null || fitnessLevel == null) return exercise;

        switch (goalType) {
            case "Lose Weight":
                if (fitnessLevel.equalsIgnoreCase("Beginner"))
                    return exercise + " - 2 sets of 10 reps";
                else if (fitnessLevel.equalsIgnoreCase("Intermediate"))
                    return exercise + " - 3 sets of 15 reps";
                else
                    return exercise + " - 4 sets of 20 reps with minimal rest";

            case "Gain Muscle":
                if (fitnessLevel.equalsIgnoreCase("Beginner"))
                    return exercise + " - 3 sets of 8 reps (moderate weight)";
                else if (fitnessLevel.equalsIgnoreCase("Intermediate"))
                    return exercise + " - 4 sets of 10 reps (heavy weight)";
                else
                    return exercise + " - 5 sets of 6 reps (progressive overload)";

            case "Maintain":
            default:
                return exercise + " - 3 sets of 12 reps";
        }
    }
}
