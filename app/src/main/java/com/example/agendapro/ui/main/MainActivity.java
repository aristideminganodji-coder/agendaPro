package com.example.agendapro.ui.main;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.agendapro.R;
import com.example.agendapro.ui.list.EventListFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;


public class MainActivity extends AppCompatActivity {
   @Override
    public void onCreate(Bundle saveInstanceState) {
       super.onCreate(saveInstanceState);
       setContentView(R.layout.activity_main);

       ImageButton buttonSearch = findViewById(R.id.buttonSearch);
       ImageButton buttonCalendar = findViewById(R.id.buttonCalendar);
       ImageButton buttonMore = findViewById(R.id.buttonMore);

       if (saveInstanceState == null) {
           loadFragment(new EventListFragment());
       }

       buttonSearch.setOnClickListener(v ->
               Toast.makeText(this, "Recherche (à venir)",Toast.LENGTH_SHORT).show());

       buttonCalendar.setOnClickListener(v ->
               Toast.makeText(this, "Calendrier (à venir)",Toast.LENGTH_SHORT).show());

       buttonMore.setOnClickListener(this::showMoreMenu);
   }

   private void showMoreMenu(android.view.View anchor) {
       PopupMenu popup = new PopupMenu(this, anchor);
       popup.getMenu().add("À propos");
       popup.setOnMenuItemClickListener(item ->{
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