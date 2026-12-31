package com.example.agendapro.ui.viewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.agendapro.data.EventRepository;
import com.example.agendapro.data.model.Event;

import java.util.List;

public class EventViewModel extends AndroidViewModel {

    private final EventRepository repository;
    private final LiveData<List<Event>> allEvents;

    public EventViewModel(@NonNull Application application){
        super(application);
        repository = EventRepository.getInstance(application);
        allEvents = repository.getAllEvents();
    }

    public LiveData<List<Event>> getAllEvents() { return allEvents; }

    public void insert(Event event) { repository.insert(event); }
    public void update(Event event) { repository.update(event); }
    public void delete(Event event) { repository.delete(event); }
    public void deleteAll() { repository.deleteAll(); }

    public LiveData<List<Event>> searchEvents(String query) {
        return repository.searchEvents(query);
    }
    public LiveData<List<Event>> getEventByDate(String date) {
        return repository.getEventsByDate(date);
    }
}
