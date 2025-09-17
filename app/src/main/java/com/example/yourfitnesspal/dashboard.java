package com.example.yourfitnesspal;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class dashboard extends AppCompatActivity {

    private Fragment homeFragment;
    private Fragment exerciseFragment;
    private Fragment notesFragment;
    private Fragment settingsFragment;
    private Fragment activeFragment;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        fragmentManager = getSupportFragmentManager();

        homeFragment = new HomeFragment();
        exerciseFragment = new ExerciseFragment();
        notesFragment = new NotesFragment();
        settingsFragment = new SettingsFragment();

        // Add all fragments and hide them except the first
        fragmentManager.beginTransaction()
                .add(R.id.fragment_container, settingsFragment, "4").hide(settingsFragment)
                .add(R.id.fragment_container, notesFragment, "3").hide(notesFragment)
                .add(R.id.fragment_container, exerciseFragment, "2").hide(exerciseFragment)
                .add(R.id.fragment_container, homeFragment, "1")
                .commit();

        activeFragment = homeFragment;

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navbar);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selected = homeFragment;
            } else if (itemId == R.id.nav_exercises) {
                selected = exerciseFragment;
            } else if (itemId == R.id.nav_notes) {
                selected = notesFragment;
            } else if (itemId == R.id.nav_settings) {
                selected = settingsFragment;
            }

            if (selected != null && selected != activeFragment) {
                fragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(selected)
                        .commit();
                activeFragment = selected;
            }

            return true;
        });
    }
}
