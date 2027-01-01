package com.example.agendapro.ui.list;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.example.agendapro.util.DateUtils;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Event> events;
    private final OnEventActionListener listener;

    public interface OnEventActionListener {
        void onEventClick(Event event);
        void onStartClick(Event event);
    }

    public EventAdapter(List<Event> events, OnEventActionListener listener) {
        this.events = events;
        this.listener = listener;
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle;
        TextView textSubTitle;
        ImageView buttonStar;
        View eventSideBar;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textSubTitle = itemView.findViewById(R.id.textSubTitle);
            eventSideBar = itemView.findViewById(R.id.event_side_bar);
            buttonStar = itemView.findViewById(R.id.buttonStar);
        }
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return events != null ? events.size() : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.textTitle.setText(event.title != null ? event.title : "Sans titre");

        // Sous-titre : heure · fin · lieu
        String subTitle;
        if (event.startTime == null || event.startTime.isEmpty()) {
            subTitle = "Pas d'heure définie";
        } else {
            subTitle = event.startTime;
            if (event.endTime != null && !event.endTime.isEmpty()) {
                subTitle += " · " + event.endTime;
            }
            if (event.location != null && !event.location.isEmpty()) {
                subTitle += " · " + event.location;
            }
        }

        boolean isPast = DateUtils.isEventPast(event);

        if (isPast) {
            // Passé : rouge, barré
            subTitle += " · Passé";
            int red = ContextCompat.getColor(holder.itemView.getContext(), R.color.error);
            holder.eventSideBar.setBackgroundColor(red);
            holder.textSubTitle.setTextColor(red);
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textTitle.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            holder.itemView.setAlpha(0.8f);

        } else if (event.isDone) {
            // Terminé manuellement (date non passée) : vert, barré
            subTitle += " · Terminé";
            int green = ContextCompat.getColor(holder.itemView.getContext(), R.color.event_green);
            holder.eventSideBar.setBackgroundColor(green);
            holder.textSubTitle.setTextColor(green);
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textTitle.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            holder.itemView.setAlpha(0.8f);

        } else {
            // Actif / futur
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.textTitle.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
            holder.textSubTitle.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            holder.itemView.setAlpha(1f);

            if (event.isImportant) {
                holder.eventSideBar.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.getContext(), R.color.event_orange));
            } else {
                int[] barColors = {
                        R.color.event_orange,
                        R.color.event_blue,
                        R.color.event_pink,
                        R.color.event_cyan
                };
                holder.eventSideBar.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.getContext(), barColors[position % barColors.length]));
            }
        }

        holder.textSubTitle.setText(subTitle);

        // Étoile (remis en actif)
        if (event.isImportant) {
            holder.buttonStar.setImageResource(R.drawable.ic_star_fill);
            holder.buttonStar.setColorFilter(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.event_orange));
        } else {
            holder.buttonStar.setImageResource(R.drawable.ic_nav_star);
            holder.buttonStar.setColorFilter(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
        }

        // Clic sur l'étoile (un seul listener, avec blocage si passé)
        holder.buttonStar.setOnClickListener(v -> {
            if (DateUtils.isEventPast(event)) {
                Toast.makeText(holder.itemView.getContext(),
                        "Événement passé : non modifiable",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) listener.onStartClick(event);
        });

        // Clic sur la carte
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(event);
        });
    }

    public void setEvents(List<Event> newEvents) {
        this.events = newEvents;
        notifyDataSetChanged();
    }
}