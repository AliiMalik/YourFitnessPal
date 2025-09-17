package com.example.yourfitnesspal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ExerciseFragment extends Fragment {

    private RecyclerView recyclerView;
    private Button btnAdd;
    private List<String> exerciseList;
    private ExerciseAdapter adapter;

    private DatabaseReference dbRef;
    private String uid;

    public ExerciseFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_exercise, container, false);

        recyclerView = view.findViewById(R.id.recycler_exercises);
        btnAdd = view.findViewById(R.id.btn_add);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        exerciseList = new ArrayList<>();
        adapter = new ExerciseAdapter(exerciseList);
        recyclerView.setAdapter(adapter);

        uid = FirebaseAuth.getInstance().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("Users").child(uid).child("exercises");

        fetchExercises();

        btnAdd.setOnClickListener(v -> {
            String newExercise = "Exercise " + (exerciseList.size() + 1);
            dbRef.push().setValue(newExercise);
        });

        adapter.setOnDeleteClickListener(position -> {
            String keyToDelete = adapter.getKeyAtPosition(position);
            dbRef.child(keyToDelete).removeValue();
        });

        return view;
    }

    private void fetchExercises() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                exerciseList.clear();
                adapter.clearKeys();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String exercise = child.getValue(String.class);
                    String key = child.getKey();
                    exerciseList.add(exercise);
                    adapter.addKey(key);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error if needed
            }
        });
    }
}
