package com.example.yourfitnesspal;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private List<String> exercises;
    private List<String> keys = new ArrayList<>();
    private OnDeleteClickListener deleteClickListener;

    private Context context;

    public ExerciseAdapter(List<String> exercises) {
        this.exercises = exercises;
    }

    public interface OnDeleteClickListener {
        void onDelete(int position);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    public void addKey(String key) {
        keys.add(key);
    }

    public String getKeyAtPosition(int position) {
        return keys.get(position);
    }

    public void clearKeys() {
        keys.clear();
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext(); // capture context here
        View view = LayoutInflater.from(context)
                .inflate(R.layout.exercise_row, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        String exercise = exercises.get(position);
        holder.exerciseName.setText(exercise);
        ;

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDelete(holder.getAdapterPosition());
            }
        });

        holder.btnUpdate.setOnClickListener(v -> showUpdateDialog(holder.getAdapterPosition()));
    }

    private void showUpdateDialog(int position) {
        String[] exerciseOptions = {
                "Push Ups", "Squats", "Lunges", "Plank", "Burpees",
                "Jumping Jacks", "Sit Ups", "Mountain Climbers", "Yoga", "Cycling","Bench Press", "Lat Pull-Down", "Shoulder Raise"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Choose Exercise Type");

        builder.setItems(exerciseOptions, (dialog, which) -> {
            String selectedExercise = exerciseOptions[which];
            exercises.set(position, selectedExercise);
            notifyItemChanged(position);

            // Update Firebase
            String uid = FirebaseAuth.getInstance().getUid();
            String key = getKeyAtPosition(position);
            FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(uid)
                    .child("exercises")
                    .child(key)
                    .setValue(selectedExercise);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView exerciseName;
        Button btnUpdate, btnDelete;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            exerciseName = itemView.findViewById(R.id.exercise_name);
            btnUpdate = itemView.findViewById(R.id.btn_update);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
