package com.example.agendapro.ui.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;

import java.util.List;


public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> events;
    private OnEventActionListener listener;

    public interface OnEventActionListener {
        void onEventClick(Event event);
        void onStartClick(Event event);
        void onDoneClick(Event event, boolean isChecked);
    }

    public EventAdapter(List<Event> events, OnEventActionListener listener){
        this.events = events;
        this.listener = listener;
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle;
        TextView textSubTitle;
        CheckBox checkDone;
        ImageView buttonStar;

        public EventViewHolder(@NonNull View itemView){
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textSubTitle = itemView.findViewById(R.id.textSubTitle);
            checkDone = itemView.findViewById(R.id.checkDone);
            buttonStar = itemView.findViewById(R.id.buttonStar);
        }
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder (@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public int getItemCount(){
        return events != null ? events.size() : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position){
        Event event = events.get(position);

        // 1. Titre
        holder.textTitle.setText(event.title);

        // 2. Sous-titre (heure - lieu ou pas d'heure defini)
        String subTitle;
        if (event.startTime == null || event.startTime.isEmpty()){
            subTitle = "Pas d'heure definie";
        }else {
            subTitle = event.startTime;
            if (event.location != null && !event.location.isEmpty()){
                subTitle += " ･ " + event.location;
            }
        }

        // 3. Detection d'evenement passer
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());// format yyyy-MM-dd
        boolean isPast = event.date != null && event.date.compareTo(today)<0;

        if (isPast){
            subTitle += " ･ Passe";
            holder.textSubTitle.setTextColor(
                    holder.itemView.getContext().getColor(R.color.error));
        }else {
            holder.textSubTitle.setTextColor(
                    holder.itemView.getContext().getColor(R.color.text_secondary));
        }
        holder.textSubTitle.setText(subTitle);

        // 4. Etoile
        if (event.isImportant){
            holder.buttonStar.setImageResource(R.drawable.ic_star_fill);
        }else {
            holder.buttonStar.setImageResource(R.drawable.ic_nav_star);
        }

        // 5. CheckBox : retirer l'ancien listener avant setChecked
        holder.checkDone.setOnCheckedChangeListener(null);
        holder.checkDone.setChecked(event.isDone);
        holder.checkDone.setOnCheckedChangeListener((buttonView , isChecked) -> {
            if (listener != null){
                listener.onDoneClick(event, isChecked);
            }
        });

        // 6. Clics ligne et etoile
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(event);
        });

        holder.buttonStar.setOnClickListener(v -> {
            if (listener != null) listener.onStartClick(event);
        });
    }

    public void setEvents(List<Event> newEvents){
        this.events = newEvents;
        notifyDataSetChanged();
    }
}
