package com.example.agendapro.ui.list;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.example.agendapro.ui.calendar.CalendarDayAdapter;
import com.example.agendapro.ui.detail.EventDetailActivity;
import com.example.agendapro.ui.viewModel.EventViewModel;
import com.example.agendapro.util.DateUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EventListFragment extends Fragment {

    private RecyclerView recyclerEvents;
    private RecyclerView recyclerCalendarDays;
    private LinearLayout emptyState;
    private LinearLayout weekStrip;
    private View monthCalendar;
    private TextView tvTodayTitle, tvEventCount, tvCalendarMonth, tvMonthYear;
    private ImageButton btnPrevMonth, btnNextMonth;
    private FloatingActionButton fabAdd;

    private EventAdapter adapter;
    private CalendarDayAdapter calendarAdapter;
    private EventViewModel viewModel;

    private List<Event> allEvents = new ArrayList<>();
    private List<Event> visibleEvents = new ArrayList<>();
    private String selectedDateStr = formatDate(Calendar.getInstance());
    private String selectedDateFilter = selectedDateStr;

    private final Calendar displayedMonth = Calendar.getInstance();

    // Déclarés AU NIVEAU DE LA CLASSE (pas dans onViewCreated)
    private final Handler timeHandler = new Handler(Looper.getMainLooper());
    private final Runnable timeTicker = new Runnable() {
        @Override
        public void run() {
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            timeHandler.postDelayed(this, 30_000);
        }
    };

    public EventListFragment() {}

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        recyclerEvents = view.findViewById(R.id.recyclerEvents);
        emptyState = view.findViewById(R.id.emptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
        tvEventCount = view.findViewById(R.id.tvEventCount);
        tvTodayTitle = view.findViewById(R.id.tvTodayTitle);
        weekStrip = view.findViewById(R.id.weekStrip);
        monthCalendar = view.findViewById(R.id.monthCalendar);

        recyclerCalendarDays = view.findViewById(R.id.recyclerCalendarDays);
        tvCalendarMonth = view.findViewById(R.id.tvCalendarMonth);
        btnPrevMonth = view.findViewById(R.id.btnPrevMonth);
        btnNextMonth = view.findViewById(R.id.btnNextMonth);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);

        recyclerEvents.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerCalendarDays.setLayoutManager(new GridLayoutManager(getContext(), 7));

        calendarAdapter = new CalendarDayAdapter(new ArrayList<>(), day -> {
            selectedDateStr = day.fullDate;
            selectedDateFilter = day.fullDate;
            updateWeekStrip();
            buildCalendarGrid();
            applyFilter();
        });
        recyclerCalendarDays.setAdapter(calendarAdapter);

        btnPrevMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            buildCalendarGrid();
        });
        btnNextMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            buildCalendarGrid();
        });

        adapter = new EventAdapter(visibleEvents, new EventAdapter.OnEventActionListener() {
            @Override
            public void onEventClick(Event event) {
                EventDetailActivity.start(requireContext(), event);
            }

            @Override
            public void onStartClick(Event event) {
                if (DateUtils.isEventPast(event)) {
                    Toast.makeText(getContext(), "Événement passé : non modifiable", Toast.LENGTH_SHORT).show();
                    return;
                }
                event.isImportant = !event.isImportant;
                viewModel.update(event);
            }
        });
        recyclerEvents.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                new EventFormBottomSheet(null, newEvent -> viewModel.insert(newEvent))
                        .show(getParentFragmentManager(), "add_event"));

        updateWeekStrip();

        viewModel.getAllEvents().observe(getViewLifecycleOwner(), events -> {
            if (events == null || events.isEmpty()) {
                seedSampleEventsIfNeeded();
                allEvents = new ArrayList<>();
            } else {
                allEvents = events;
            }
            updateWeekStrip();
            buildCalendarGrid();
            applyFilter();
        });
    }

    public void toggleCalendar() {
        if (monthCalendar.getVisibility() == View.VISIBLE) {
            monthCalendar.setVisibility(View.GONE);
            weekStrip.setVisibility(View.VISIBLE);
            if (tvMonthYear != null) tvMonthYear.setVisibility(View.VISIBLE);
            updateWeekStrip();
        } else {
            monthCalendar.setVisibility(View.VISIBLE);
            weekStrip.setVisibility(View.GONE);
            if (tvMonthYear != null) tvMonthYear.setVisibility(View.GONE);
            buildCalendarGrid();
        }
    }

    private void applyFilter() {
        visibleEvents = new ArrayList<>();
        for (Event e : allEvents) {
            if (selectedDateFilter == null || selectedDateFilter.equals(e.date)) {
                visibleEvents.add(e);
            }
        }

        if (selectedDateFilter != null) {
            String todayStr = formatDate(Calendar.getInstance());
            if (selectedDateFilter.equals(todayStr)) {
                tvTodayTitle.setText("Aujourd'hui");
            } else {
                tvTodayTitle.setText(formatDateFrench(selectedDateFilter));
            }
        } else {
            tvTodayTitle.setText("Aujourd'hui");
        }

        adapter.setEvents(visibleEvents);
        tvEventCount.setText(visibleEvents.size() + (visibleEvents.size() <= 1 ? " événement" : " événements"));
        updateEmptyState();
    }

    private void buildCalendarGrid() {
        Set<String> datesWithEvents = new HashSet<>();
        for (Event e : allEvents) {
            if (e.date != null) datesWithEvents.add(e.date);
        }

        SimpleDateFormat sdfMonth = new SimpleDateFormat("MMMM yyyy", Locale.FRENCH);
        tvCalendarMonth.setText(sdfMonth.format(displayedMonth.getTime()));

        List<CalendarDayAdapter.CalendarDay> days = new ArrayList<>();
        Calendar cal = (Calendar) displayedMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        cal.add(Calendar.DAY_OF_MONTH, -firstDayOffset);

        for (int i = 0; i < 42; i++) {
            CalendarDayAdapter.CalendarDay d = new CalendarDayAdapter.CalendarDay();
            d.dayNumber = cal.get(Calendar.DAY_OF_MONTH);
            d.fullDate = formatDate(cal);
            d.inCurrentMonth = cal.get(Calendar.MONTH) == displayedMonth.get(Calendar.MONTH);
            d.hasEvents = datesWithEvents.contains(d.fullDate);
            d.isSelected = d.fullDate.equals(selectedDateStr);
            days.add(d);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        calendarAdapter = new CalendarDayAdapter(days, day -> {
            selectedDateStr = day.fullDate;
            selectedDateFilter = day.fullDate;
            updateWeekStrip();
            buildCalendarGrid();
            applyFilter();
        });
        recyclerCalendarDays.setAdapter(calendarAdapter);
    }

    private void updateWeekStrip() {
        if (weekStrip == null || getContext() == null) return;
        weekStrip.removeAllViews();
        updateMonthLabel();

        Calendar base = Calendar.getInstance();
        try {
            base.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDateStr));
        } catch (Exception ignored) {}

        int diff = base.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        base.add(Calendar.DAY_OF_MONTH, -diff);

        SimpleDateFormat sdfDayName = new SimpleDateFormat("EEE", Locale.FRENCH);

        for (int i = 0; i < 7; i++) {
            View dayView = LayoutInflater.from(getContext()).inflate(R.layout.item_week_day, weekStrip, false);
            TextView tvName = dayView.findViewById(R.id.tvWeekDayName);
            TextView tvNum = dayView.findViewById(R.id.tvWeekDayNumber);

            String dateStr = formatDate(base);
            String dayName = sdfDayName.format(base.getTime());
            dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1).toLowerCase();

            tvName.setText(dayName);
            tvNum.setText(String.valueOf(base.get(Calendar.DAY_OF_MONTH)));

            if (dateStr.equals(selectedDateStr)) {
                tvNum.setBackgroundResource(R.drawable.bg_day_pill);
                tvNum.setTextColor(ContextCompat.getColor(getContext(), R.color.white));
                tvName.setTextColor(ContextCompat.getColor(getContext(), R.color.text_primary));
            } else {
                tvNum.setBackground(null);
                tvNum.setTextColor(ContextCompat.getColor(getContext(), R.color.text_primary));
                tvName.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            }

            final String clickedDate = dateStr;
            dayView.setOnClickListener(v -> {
                selectedDateStr = clickedDate;
                selectedDateFilter = clickedDate;
                updateWeekStrip();
                buildCalendarGrid();
                applyFilter();
            });

            weekStrip.addView(dayView);
            base.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void updateMonthLabel() {
        if (tvMonthYear == null) return;
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTime(in.parse(selectedDateStr));
            String label = new SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
                    .format(cal.getTime()).toUpperCase(Locale.FRENCH);
            tvMonthYear.setText(label);
        } catch (Exception ignored) {
            tvMonthYear.setText(selectedDateStr);
        }
    }

    private void seedSampleEventsIfNeeded() {
        Context ctx = requireContext();
        SharedPreferences prefs = ctx.getSharedPreferences("agendapro_prefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("sample_seeded", false)) return;
        prefs.edit().putBoolean("sample_seeded", true).apply();
        for (Event e : SampleEvent.getSampleEvent()) {
            e.id = 0;
            viewModel.insert(e);
        }
    }

    private void updateEmptyState() {
        boolean isEmpty = visibleEvents == null || visibleEvents.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerEvents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private String formatDateFrench(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTime(in.parse(isoDate));
            return new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH).format(cal.getTime());
        } catch (Exception e) {
            return isoDate;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
        timeHandler.removeCallbacks(timeTicker);
        timeHandler.postDelayed(timeTicker, 30_000);
    }

    @Override
    public void onPause() {
        super.onPause();
        timeHandler.removeCallbacks(timeTicker);
    }

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    private static String formatDate(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }
}