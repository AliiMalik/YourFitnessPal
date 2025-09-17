package com.example.yourfitnesspal;

public class User {
    private String uid;
    private String username;
    private String email;
    private String goalType;
    private String fitnessLevel;
    private int maintenanceCalories;
    private int stepCount;
    private String notes; // new field

    public User() {
        // Required empty constructor for Firebase
    }

    public User(String uid, String username, String email, String goalType, String fitnessLevel, int maintenanceCalories, int stepCount) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.goalType = goalType;
        this.fitnessLevel = fitnessLevel;
        this.maintenanceCalories = maintenanceCalories;
        this.stepCount = stepCount;
        this.notes = "";
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGoalType() { return goalType; }
    public void setGoalType(String goalType) { this.goalType = goalType; }

    public String getFitnessLevel() { return fitnessLevel; }
    public void setFitnessLevel(String fitnessLevel) { this.fitnessLevel = fitnessLevel; }

    public int getMaintenanceCalories() { return maintenanceCalories; }
    public void setMaintenanceCalories(int maintenanceCalories) { this.maintenanceCalories = maintenanceCalories; }

    public int getStepCount() { return stepCount; }
    public void setStepCount(int stepCount) { this.stepCount = stepCount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
