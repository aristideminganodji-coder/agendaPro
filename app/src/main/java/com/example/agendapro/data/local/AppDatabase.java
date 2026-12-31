package com.example.agendapro.data.local;


import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.Room;
import android.content.Context;

import com.example.agendapro.data.model.Event;

// Annotation
@Database(entities = {Event.class}, version = 1, exportSchema = false) // prepare la version de la table
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract EventDao eventDao(); // Donne acces aux requette SQL

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE  = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "agendapro.db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
