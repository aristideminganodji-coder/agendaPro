package com.example.agendapro.ui.list;


import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.example.agendapro.ui.viewModel.EventViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class EventListFragment extends Fragment {
    private RecyclerView recyclerEvents;
    private LinearLayout emptyState;
    private TextView tvEventCount;
    private EventAdapter adapter;
    private FloatingActionButton fabAdd;
    private EventViewModel viewModel;
    private List<Event> eventList = new ArrayList<>();

    public EventListFragment() {}

    @Override
    public void onViewCreated(@NonNull View view, @NonNull Bundle saveInstanceState) {
        super.onViewCreated(view, saveInstanceState);

        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        recyclerEvents = view.findViewById(R.id.recyclerEvents);
        emptyState = view.findViewById(R.id.emptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
        tvEventCount = view.findViewById(R.id.tvEventCount);

        recyclerEvents.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new EventAdapter(eventList, new EventAdapter.OnEventActionListener() {
            @Override
            public void onEventClick(Event event) {
                Toast.makeText(getContext(), event.title, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onStartClick(Event event) {
                event.isImportant = !event.isImportant;
                viewModel.update(event); // met a jour Room (LiveData refresh la list)
            }
        });

        recyclerEvents.setAdapter(adapter);

        // Obervation de la base Room
        viewModel.getAllEvents().observe(getViewLifecycleOwner(), events -> {
            if (events == null || events.isEmpty()) {
                seedSampleEventsIfNeeded();
            }
            eventList = events != null ? events : new ArrayList<>();
            adapter.setEvents(eventList);
            tvEventCount.setText(eventList.size() + " événements");
            updateEmptyState();
        });
        fabAdd.setOnClickListener(v ->
                Toast.makeText(getContext(), "Ajouter un événement", Toast.LENGTH_SHORT).show());
    }

    private void seedSampleEventsIfNeeded() {
        Context ctx = requireContext();
        SharedPreferences prefs = ctx.getSharedPreferences("agendapro_prefs", Context.MODE_PRIVATE);
        boolean seeded = prefs.getBoolean("sample_seede", false);
        if (!seeded) {
            prefs.edit().putBoolean("sample_seede", true).apply();
            for (Event e : SampleEvent.getSampleEvent()) {
                e.id = 0; // laisser la Room generer l'id
                viewModel.insert(e);
            }
        }
    }

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    private void updateEmptyState() {
        boolean isEmpty = eventList == null || eventList.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerEvents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}