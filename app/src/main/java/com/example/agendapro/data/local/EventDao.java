package com.example.agendapro.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import androidx.lifecycle.LiveData;

import com.example.agendapro.data.model.Event;

import java.util.List;

@Dao
public interface EventDao {
    // Mode d'ecriture du CRUD
    @Insert void insert(Event event);
    @Update void update(Event event);
    @Delete void delete(Event event);
    @Query("DELETE FROM events") void deleteAll();

    // Mode de lecture avec LiveData
    // Tous les événements triés par date puis heure de début
    @Query("SELECT * FROM events ORDER BY date ASC, startTime ASC")
    LiveData<List<Event>> getAllEvents();

    // Les evenements d'une date donne
    @Query("SELECT * FROM events WHERE date = :targetDate ORDER BY startTime ASC")
    LiveData<List<Event>> getEventsByDate(String targetDate);

    // Recuperer les evenements par leur id
    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    LiveData<List<Event>> getEventById(int eventId);

    // Pour la recherche d'evenement
    @Query("SELECT * FROM events WHERE title LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%' ORDER BY date ASC")
    LiveData<List<Event>> searchEvents(String query);
}
