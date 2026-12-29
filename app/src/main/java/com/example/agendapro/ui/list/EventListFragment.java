package com.example.agendapro.ui.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class EventListFragment extends Fragment {
    private RecyclerView recyclerEvents;
    private LinearLayout emptyState;
    private EventAdapter adapter;
    private FloatingActionButton fabAdd;
    List<Event> eventList;

    public EventListFragment() {}

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        // 1. Recuperer les vues
        recyclerEvents = view.findViewById(R.id.recyclerEvents);
        emptyState = view.findViewById(R.id.emptyState);
        fabAdd = view.findViewById(R.id.fabAdd);

        // 2. Charger les donnees de test
        eventList = SampleEvent.getSampleEvent();

        // 3. RecyclerView + Adapter
        recyclerEvents.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new EventAdapter(eventList, new EventAdapter.OnEventActionListener(){
            @Override
            public void onEventClick(Event event) {
                Toast.makeText(getContext(), event.title, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onStartClick(Event event){
                // click sur l'etoile on inverse l'importance
                event.isImportant = !event.isImportant;
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onDoneClick(Event event, boolean isChecked){
                event.isDone = isChecked;
                adapter.notifyDataSetChanged();
            }
        });

        recyclerEvents.setAdapter(adapter);

        // 4. Etat vide
        updateEmptyState();

        // 5. Boutton "+"
        fabAdd.setOnClickListener(v ->
                Toast.makeText(getContext(), "Ajouter un événement",Toast.LENGTH_SHORT).show());

    }

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    private void updateEmptyState(){
        boolean isEmpty = eventList == null || eventList.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerEvents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
