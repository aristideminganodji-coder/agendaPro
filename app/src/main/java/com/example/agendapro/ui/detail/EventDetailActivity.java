package com.example.agendapro.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.example.agendapro.ui.list.EventFormBottomSheet;
import com.example.agendapro.ui.viewModel.EventViewModel;
import com.example.agendapro.util.DateUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EventDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_START = "startTime";
    public static final String EXTRA_END = "endTime";
    public static final String EXTRA_LOCATION = "location";
    public static final String EXTRA_DESCRIPTION = "description";
    public static final String EXTRA_IMPORTANT = "isImportant";
    public static final String EXTRA_DONE = "isDone";
    public static final String EXTRA_REMINDER = "reminderMinutes";

    private EventViewModel viewModel;
    private Event currentEvent;

    private TextView tvDetailTitle, tvDetailDate, tvDetailTime, tvDetailLocation,
            tvDetailReminder, tvDetailDescription;
    private ImageView ivDetailStar;
    private CheckBox cbDetailDone;
    private View viewDetailSideBar;
    private ImageButton btnEditDetail;
    private MaterialButton btnUpdateDetail;

    public static void start(Context context, Event event) {
        Intent intent = new Intent(context, EventDetailActivity.class);
        intent.putExtra(EXTRA_ID, event.id);
        intent.putExtra(EXTRA_TITLE, event.title);
        intent.putExtra(EXTRA_DATE, event.date);
        intent.putExtra(EXTRA_START, event.startTime);
        intent.putExtra(EXTRA_END, event.endTime);
        intent.putExtra(EXTRA_LOCATION, event.location);
        intent.putExtra(EXTRA_DESCRIPTION, event.description);
        intent.putExtra(EXTRA_IMPORTANT, event.isImportant);
        intent.putExtra(EXTRA_DONE, event.isDone);
        intent.putExtra(EXTRA_REMINDER, event.reminderMinutes);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        currentEvent = new Event();
        currentEvent.id = getIntent().getIntExtra(EXTRA_ID, 0);
        currentEvent.title = getIntent().getStringExtra(EXTRA_TITLE);
        currentEvent.date = getIntent().getStringExtra(EXTRA_DATE);
        currentEvent.startTime = getIntent().getStringExtra(EXTRA_START);
        currentEvent.endTime = getIntent().getStringExtra(EXTRA_END);
        currentEvent.location = getIntent().getStringExtra(EXTRA_LOCATION);
        currentEvent.description = getIntent().getStringExtra(EXTRA_DESCRIPTION);
        currentEvent.isImportant = getIntent().getBooleanExtra(EXTRA_IMPORTANT, false);
        currentEvent.isDone = getIntent().getBooleanExtra(EXTRA_DONE, false);
        currentEvent.reminderMinutes = getIntent().getIntExtra(EXTRA_REMINDER, -1);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailTime = findViewById(R.id.tvDetailTime);
        tvDetailLocation = findViewById(R.id.tvDetailLocation);
        tvDetailReminder = findViewById(R.id.tvDetailReminder);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        ivDetailStar = findViewById(R.id.ivDetailStar);
        cbDetailDone = findViewById(R.id.cbDetailDone);
        viewDetailSideBar = findViewById(R.id.viewDetailSideBar);

        ImageButton btnBack = findViewById(R.id.btnBackDetail);
        btnEditDetail = findViewById(R.id.btnEditDetail);
        ImageButton btnDelete = findViewById(R.id.btnDeleteDetail);
        btnUpdateDetail = findViewById(R.id.btnUpdateDetail);

        btnBack.setOnClickListener(v -> finish());
        btnEditDetail.setOnClickListener(v -> openEditSheet());
        btnUpdateDetail.setOnClickListener(v -> openEditSheet());
        btnDelete.setOnClickListener(v -> confirmDelete());

        ivDetailStar.setOnClickListener(v -> {
            if (DateUtils.isEventPast(currentEvent)) {
                Toast.makeText(this, "Événement passé : non modifiable", Toast.LENGTH_SHORT).show();
                return;
            }
            currentEvent.isImportant = !currentEvent.isImportant;
            viewModel.update(currentEvent);
            bind(currentEvent);
        });

        cbDetailDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (DateUtils.isEventPast(currentEvent)) {
                cbDetailDone.setChecked(true);
                return;
            }
            currentEvent.isDone = isChecked;
            viewModel.update(currentEvent);
            Toast.makeText(this,
                    isChecked ? "Marqué comme terminé" : "Marqué comme non terminé",
                    Toast.LENGTH_SHORT).show();
        });

        bind(currentEvent);
    }

    private void bind(Event e) {
        boolean isPast = DateUtils.isEventPast(e);
        boolean isTerminated = isPast || e.isDone;

        tvDetailTitle.setText(e.title != null && !e.title.isEmpty() ? e.title : "Sans titre");
        tvDetailDate.setText(formatDateFrench(e.date));

        if (e.startTime == null || e.startTime.isEmpty()) {
            tvDetailTime.setText("Pas d'heure définie");
        } else if (e.endTime == null || e.endTime.isEmpty()) {
            tvDetailTime.setText(e.startTime);
        } else {
            tvDetailTime.setText(e.startTime + " – " + e.endTime);
        }

        tvDetailLocation.setText(
                e.location != null && !e.location.isEmpty() ? e.location : "Aucun lieu");

        tvDetailDescription.setText(
                e.description != null && !e.description.isEmpty() ? e.description : "Aucune description");

        tvDetailReminder.setText("Rappel : " + reminderLabel(e.reminderMinutes));

        // Titre barré si passé ou terminé
        if (isTerminated) {
            tvDetailTitle.setPaintFlags(tvDetailTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvDetailTitle.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        } else {
            tvDetailTitle.setPaintFlags(tvDetailTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            tvDetailTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        }

        // Couleur barre latérale + étoile
        if (isPast) {
            e.isDone = true;
            cbDetailDone.setChecked(true);
            cbDetailDone.setEnabled(false);
            cbDetailDone.setAlpha(0.6f);

            // Non modifiable si passé
            btnEditDetail.setEnabled(false);
            btnEditDetail.setAlpha(0.35f);
            btnUpdateDetail.setEnabled(false);
            btnUpdateDetail.setAlpha(0.4f);
            ivDetailStar.setEnabled(false);
            ivDetailStar.setAlpha(0.5f);

            ivDetailStar.setImageResource(R.drawable.ic_nav_star);
            ivDetailStar.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            viewDetailSideBar.setBackgroundColor(ContextCompat.getColor(this, R.color.error));

        } else if (e.isDone) {
            cbDetailDone.setEnabled(true);
            cbDetailDone.setAlpha(1f);
            cbDetailDone.setChecked(true);

            btnEditDetail.setEnabled(true);
            btnEditDetail.setAlpha(1f);
            btnUpdateDetail.setEnabled(true);
            btnUpdateDetail.setAlpha(1f);
            ivDetailStar.setEnabled(true);
            ivDetailStar.setAlpha(1f);

            ivDetailStar.setImageResource(e.isImportant ? R.drawable.ic_star_fill : R.drawable.ic_nav_star);
            ivDetailStar.setColorFilter(ContextCompat.getColor(this,
                    e.isImportant ? R.color.event_orange : R.color.text_secondary));
            viewDetailSideBar.setBackgroundColor(ContextCompat.getColor(this, R.color.event_green));

        } else {
            cbDetailDone.setEnabled(true);
            cbDetailDone.setAlpha(1f);
            cbDetailDone.setChecked(false);

            btnEditDetail.setEnabled(true);
            btnEditDetail.setAlpha(1f);
            btnUpdateDetail.setEnabled(true);
            btnUpdateDetail.setAlpha(1f);
            ivDetailStar.setEnabled(true);
            ivDetailStar.setAlpha(1f);

            ivDetailStar.setImageResource(e.isImportant ? R.drawable.ic_star_fill : R.drawable.ic_nav_star);
            ivDetailStar.setColorFilter(ContextCompat.getColor(this,
                    e.isImportant ? R.color.event_orange : R.color.text_secondary));
            viewDetailSideBar.setBackgroundColor(ContextCompat.getColor(this,
                    e.isImportant ? R.color.event_orange : R.color.event_blue));
        }
    }

    private void openEditSheet() {
        if (DateUtils.isEventPast(currentEvent)) {
            Toast.makeText(this, "Événement passé : non modifiable", Toast.LENGTH_SHORT).show();
            return;
        }
        new EventFormBottomSheet(
                currentEvent,
                updated -> {
                    currentEvent = updated;
                    viewModel.update(updated);
                    bind(currentEvent);
                },
                () -> {
                    viewModel.delete(currentEvent);
                    finish();
                }
        ).show(getSupportFragmentManager(), "edit_from_detail");
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer cet événement ?")
                .setMessage("« " + currentEvent.title + " » sera définitivement supprimé.\n\nCette action est irréversible.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    viewModel.delete(currentEvent);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String formatDateFrench(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "Date non définie";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTime(in.parse(isoDate));
            return new SimpleDateFormat("EEE d MMM yyyy", Locale.FRENCH).format(cal.getTime());
        } catch (Exception e) {
            return isoDate;
        }
    }

    private String reminderLabel(int m) {
        if (m < 0) return "Aucun rappel";
        if (m == 0) return "À l'heure";
        if (m == 60) return "1 heure avant";
        if (m == 1440) return "1 jour avant";
        return m + " minutes avant";
    }
}