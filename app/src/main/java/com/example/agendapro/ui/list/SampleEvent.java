package com.example.agendapro.ui.list;

import com.example.agendapro.data.model.Event;
import java.util.ArrayList;
import java.util.List;

public class SampleEvent {
    public static List<Event> getSampleEvent(){
        List<Event> events = new ArrayList<>();

        // reunion en equipe - 09 : 00 - Salle B - important
        events.add(new Event(
                1,
                "Réunion équipe",
                "2027-02-18",
                "09:00",
                "10:30",
                "Salle B",
                "point Hebdomadaire sur l'avancement du projet",
                true,
                false,
                10
        ));

        events.add(new Event(
               2,
               "Déjeuner avec Sarah",
                "2027-02-19",
                "12:30",
                "14:00",
                "le jardin",
                "Petit dejeuner entre copine pour se changer les idees",
                false,
                false,
                5
        ));
       events.add(new Event(
                3,
                "Séance de sport",
                "2026-02-15",
                "18:30",
                "19:30",
                null,
                null,
                false,
                true,
                5
        ));

        events.add(new Event(
                4,
                "Appeler le médecin",
                "2026-02-10",
                "10:00",
                "10:30",
                null,
                "Appeler le medecin pour parler du rdv  pour la consultation",
                true,
                false,
                5
        ));

        events.add(new Event(
                5,
                "Lire un livre",
                "2026-02-21",
                null,
                null,
                "Le Jardin",
                null,
                false,
                false,
                -1
        ));

        return events;
    }
}
