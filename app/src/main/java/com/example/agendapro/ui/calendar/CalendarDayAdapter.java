package com.example.agendapro.ui.calendar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;

import java.util.List;

public class CalendarDayAdapter extends RecyclerView.Adapter<CalendarDayAdapter.DayViewHolder>{
    public static class CalendarDay {
        public int dayNumber;
        public String fullDate;       // yyyy-MM-dd
        public boolean inCurrentMonth;
        public boolean hasEvents;
        public boolean isSelected;
        public boolean isToday;
    }

    public interface OnDayClickListener {
        void onDayClick(CalendarDay day);
    }

    private final List<CalendarDay> days;
    private final OnDayClickListener listener;

    public CalendarDayAdapter(List<CalendarDay> days, OnDayClickListener listener) {
        this.days = days;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new DayViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        CalendarDay day = days.get(position);
        holder.tvDayNumber.setText(String.valueOf(day.dayNumber));

        if (day.isSelected) {
            holder.tvDayNumber.setBackgroundResource(R.drawable.bg_calendar_day_selected);
            holder.tvDayNumber.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
        } else {
            holder.tvDayNumber.setBackground(null);
            int color = day.inCurrentMonth
                    ? ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary)
                    : ContextCompat.getColor(holder.itemView.getContext(), R.color.text_hint);
            holder.tvDayNumber.setTextColor(color);
        }

        holder.dotEvent.setVisibility(day.hasEvents ? View.VISIBLE : View.GONE);
        holder.itemView.setAlpha(day.inCurrentMonth ? 1f : 0.45f);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(day);
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayNumber;
        View dotEvent;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            dotEvent = itemView.findViewById(R.id.dotEvent);
        }
    }
}
