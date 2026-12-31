package com.example.agendapro.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    public int id;
    @NonNull
    public String title;
    @NonNull
    public String date;
    public String startTime, endTime, location, description;
    public boolean isImportant;
    public boolean isDone;
    public int reminderMinutes;

    public Event() {}

    public Event(
            int id,String title, String date, String startTime, String endTime,
            String location, String description, boolean isImportant, boolean isDone, int reminderMinutes
    ){
        this.id = id;
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.description = description;
        this.isImportant = isImportant;
        this.isDone = isDone;
        this.reminderMinutes = reminderMinutes;
    }
}
