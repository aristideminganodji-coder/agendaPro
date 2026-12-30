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
    }

    public EventAdapter(List<Event> events, OnEventActionListener listener){
        this.events = events;
        this.listener = listener;
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle;
        TextView textSubTitle;
        ImageView buttonStar;

        View eventSideBar;

        public EventViewHolder(@NonNull View itemView){
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textSubTitle = itemView.findViewById(R.id.textSubTitle);
            eventSideBar = itemView.findViewById(R.id.event_side_bar);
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
            subTitle = "Pas d'heure définie";
        }else {
            subTitle = event.startTime;
            if (event.endTime != null && !event.endTime.isEmpty()) {
                subTitle += " ･ " + event.endTime;
            }
            if (event.location != null && !event.location.isEmpty()) {
                subTitle += " ･ " + event.location;
            }
        }

        // 3. Detection d'evenement passer
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());// format yyyy-MM-dd
        boolean isPast = event.date != null && event.date.compareTo(today)<0;

        if (isPast){
            subTitle += " ･ Passé";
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
            holder.buttonStar.setColorFilter(holder.itemView.getContext().getColor(R.color.event_orange));
        }else {
            holder.buttonStar.setImageResource(R.drawable.ic_nav_star);
            holder.buttonStar.setColorFilter(holder.itemView.getContext().getColor(R.color.text_secondary));
        }

        // 5. Barre lateral d'un evenement
        int[] barColors = {
                R.color.event_orange,
                R.color.event_blue,
                R.color.event_pink,
                R.color.event_cyan,
                R.color.event_green,
                R.color.event_purple
        };
        int barColorRes = event.isImportant
                ? R.color.event_orange
                : barColors[position % barColors.length];
        holder.eventSideBar.setBackgroundColor(holder.itemView.getContext().getColor(barColorRes));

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
