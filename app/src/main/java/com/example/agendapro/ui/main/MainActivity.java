package com.example.agendapro.ui.main;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import androidx.appcompat.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.agendapro.R;
import com.example.agendapro.ui.list.EventListFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import android.content.Intent;
import com.example.agendapro.ui.search.SearchActivity;


public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageButton buttonSearch = findViewById(R.id.buttonSearch);
        ImageButton buttonCalendar = findViewById(R.id.buttonCalendar);
        ImageButton buttonMore = findViewById(R.id.buttonMore);

        if (savedInstanceState == null) {
            loadFragment(new EventListFragment());
        }

        // Recherche (on branchera plus tard)
        buttonSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        // Déplier / replier le calendrier mensuel
        buttonCalendar.setOnClickListener(v -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
            if (current instanceof EventListFragment) {
                ((EventListFragment) current).toggleCalendar();
            }
        });

        // Menu ⋮ -> À propos
        buttonMore.setOnClickListener(this::showMoreMenu);
    }

    private void showMoreMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add("À propos");
        popup.setOnMenuItemClickListener(item -> {
            if ("À propos".equals(item.getTitle().toString())) {
                showAboutDialog();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("AgendaPro")
                .setMessage("Application de gestion d'événements et d'agenda personnel.")
                .setPositiveButton("Fermer", null)
                .show();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}