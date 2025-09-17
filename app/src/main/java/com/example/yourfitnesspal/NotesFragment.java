package com.example.yourfitnesspal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class NotesFragment extends Fragment {

    private EditText etNotes;
    private Button btnSave;

    private DatabaseReference dbRef;
    private String uid;

    public NotesFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        etNotes = view.findViewById(R.id.et_notes);
        btnSave = view.findViewById(R.id.btn_save_notes);

        uid = FirebaseAuth.getInstance().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        // 🔄 Load existing note from database
        dbRef.child(uid).child("notes").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String note = snapshot.getValue(String.class);
                if (note != null) {
                    etNotes.setText(note);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Failed to load notes", Toast.LENGTH_SHORT).show();
            }
        });

        // 💾 Save note to database
        btnSave.setOnClickListener(v -> {
            String note = etNotes.getText().toString().trim();
            if (!note.isEmpty()) {
                dbRef.child(uid).child("notes").setValue(note)
                        .addOnSuccessListener(unused ->
                                Toast.makeText(getActivity(), "Note Saved!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(getActivity(), "Failed to save", Toast.LENGTH_SHORT).show());
            } else {
                Toast.makeText(getActivity(), "Please write something", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}
