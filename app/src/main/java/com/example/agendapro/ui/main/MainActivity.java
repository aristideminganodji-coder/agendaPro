package com.example.agendapro.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.example.agendapro.R;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.agendapro.ui.calendar.CalendarFragment;
import com.example.agendapro.ui.important.ImportantFragment;
import com.example.agendapro.ui.list.EventListFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav =(BottomNavigationView) findViewById(R.id.bottomNav);

        // 1. Charger le fragment par défaut ("Tous") au démarrage
        if (savedInstanceState == null){
            loadFragment(new EventListFragment()); // Remplacez par le nom exact de votre fragment "Tous"
            bottomNav.setSelectedItemId(R.id.nav_all);
        }

        // 2. Gérer les clics sur les onglets
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_all){
                fragment = new EventListFragment(); //Fragment pour tous
            }else if (itemId == R.id.nav_calendar){
                fragment = new CalendarFragment();
            }else if (itemId == R.id.nav_important){
                fragment = new ImportantFragment();
            }

            if (fragment != null){
                loadFragment(fragment);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}