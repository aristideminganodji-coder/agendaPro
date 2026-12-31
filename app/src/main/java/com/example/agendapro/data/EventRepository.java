package com.example.agendapro.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.agendapro.data.local.AppDatabase;
import com.example.agendapro.data.local.EventDao;
import com.example.agendapro.data.model.Event;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventRepository {

    private final EventDao eventDao;
    private final ExecutorService executorService;
    private static volatile EventRepository INSTANCE;

    // Constructeur privé : on récupère le DAO depuis la base
    private EventRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.eventDao = db.eventDao();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // Singleton : une seule instance dans toute l'app
    public static EventRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EventRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new EventRepository(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    //  Écritures sur un thread en arrière-plan
    public void insert(Event event) {
        executorService.execute(() -> eventDao.insert(event));
    }

    public void update(Event event) {
        executorService.execute(() -> eventDao.update(event));
    }

    public void delete(Event event) {
        executorService.execute(() -> eventDao.delete(event));
    }

    public void deleteAll() {
        executorService.execute(eventDao::deleteAll);
    }

    // Gestion de l'asynchronisme
    public LiveData<List<Event>> getAllEvents() {
        return eventDao.getAllEvents();
    }

    public LiveData<List<Event>> getEventsByDate(String date) {
        return eventDao.getEventsByDate(date);
    }

    public LiveData<List<Event>> getEventById(int id) {
        return eventDao.getEventById(id);
    }

    public LiveData<List<Event>> searchEvents(String query) {
        return eventDao.searchEvents(query);
    }
}