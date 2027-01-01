package com.example.agendapro.util;

import com.example.agendapro.data.model.Event;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    public static boolean isEventPast(Event event) {
        if (event == null || event.date == null || event.date.isEmpty()) return false;

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int dateCmp = event.date.compareTo(today);

        if (dateCmp < 0) return true;
        if (dateCmp > 0) return false;

        // Même jour : on compare l'heure de fin (ou de début, sinon toute la journée)
        String timeToCompare = null;
        if (event.endTime != null && !event.endTime.isEmpty()) {
            timeToCompare = event.endTime;
        } else if (event.startTime != null && !event.startTime.isEmpty()) {
            timeToCompare = event.startTime;
        }

        // Événement sans heure aujourd'hui : considéré non passé
        if (timeToCompare == null) return false;

        String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        return currentTime.compareTo(timeToCompare) > 0;
    }
}