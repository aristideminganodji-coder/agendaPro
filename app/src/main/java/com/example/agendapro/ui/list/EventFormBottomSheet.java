package com.example.agendapro.ui.list;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EventFormBottomSheet extends BottomSheetDialogFragment {

    public interface OnEventSaved {
        void onSaved(Event event);
    }

    private final Event existing;
    private final OnEventSaved callback;
    private final Runnable onDelete;

    private EditText editTitle;
    private TextView tvTitleError, tvDateTimeSummary, tvDateValue, tvStartTimeValue,
            tvEndTimeValue, tvLocationValue, tvReminderValue, tvDescriptionValue, tvSheetTitle;
    private View titleLine;
    private MaterialButton btnCreate;
    private MaterialButton btnDelete;

    private String dateStr;
    private String startTimeStr = "";
    private String endTimeStr = "";
    private String locationStr = "";
    private String descriptionStr = "";
    private int reminderMinutes = 10;
    private boolean isImportant = false;
    private boolean isDone = false;

    public EventFormBottomSheet(@Nullable Event existing, OnEventSaved callback) {
        this(existing, callback, null);
    }

    public EventFormBottomSheet(@Nullable Event existing, OnEventSaved callback, @Nullable Runnable onDelete) {
        this.existing = existing;
        this.callback = callback;
        this.onDelete = onDelete;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_event, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editTitle = view.findViewById(R.id.editTitle);
        titleLine = view.findViewById(R.id.titleLine);
        tvTitleError = view.findViewById(R.id.tvTitleError);
        tvDateTimeSummary = view.findViewById(R.id.tvDateTimeSummary);
        tvDateValue = view.findViewById(R.id.tvDateValue);
        tvStartTimeValue = view.findViewById(R.id.tvStartTimeValue);
        tvEndTimeValue = view.findViewById(R.id.tvEndTimeValue);
        tvLocationValue = view.findViewById(R.id.tvLocationValue);
        tvReminderValue = view.findViewById(R.id.tvReminderValue);
        tvDescriptionValue = view.findViewById(R.id.tvDescriptionValue);
        tvSheetTitle = view.findViewById(R.id.tvSheetTitle);
        btnCreate = view.findViewById(R.id.btnCreate);
        btnDelete = view.findViewById(R.id.btnDelete);
        ImageButton btnClose = view.findViewById(R.id.btnClose);

        Calendar now = Calendar.getInstance();
        dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now.getTime());

        if (existing != null) {
            editTitle.setText(existing.title);
            dateStr = existing.date != null ? existing.date : dateStr;
            startTimeStr = existing.startTime != null ? existing.startTime : "";
            endTimeStr = existing.endTime != null ? existing.endTime : "";
            locationStr = existing.location != null ? existing.location : "";
            descriptionStr = existing.description != null ? existing.description : "";
            reminderMinutes = existing.reminderMinutes;
            isImportant = existing.isImportant;
            isDone = existing.isDone;

            tvSheetTitle.setText("Modifier l'événement");
            btnCreate.setText("Enregistrer les modifications");
            btnCreate.setEnabled(true);
            btnCreate.setAlpha(1f);

            if (onDelete != null) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> confirmDelete());
            }
        } else {
            btnCreate.setEnabled(false);
            btnCreate.setAlpha(0.45f);
            btnDelete.setVisibility(View.GONE);
        }

        refreshLabels();

        editTitle.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean empty = s.toString().trim().isEmpty();
                tvTitleError.setVisibility(empty ? View.VISIBLE : View.GONE);
                titleLine.setBackgroundColor(ContextCompat.getColor(requireContext(),
                        empty ? R.color.error : R.color.divider));
                btnCreate.setEnabled(!empty);
                btnCreate.setAlpha(empty ? 0.45f : 1f);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnClose.setOnClickListener(v -> dismiss());

        view.findViewById(R.id.rowDate).setOnClickListener(v -> pickDate());
        view.findViewById(R.id.rowStartTime).setOnClickListener(v -> pickTime(true));
        view.findViewById(R.id.rowEndTime).setOnClickListener(v -> pickTime(false));
        view.findViewById(R.id.rowLocation).setOnClickListener(v -> pickLocation());
        view.findViewById(R.id.rowReminder).setOnClickListener(v -> pickReminder());
        view.findViewById(R.id.rowDescription).setOnClickListener(v -> pickDescription());

        btnCreate.setOnClickListener(v -> save());
    }

    private void refreshLabels() {
        tvDateValue.setText(dateStr);
        tvStartTimeValue.setText(startTimeStr.isEmpty() ? "Aucune" : startTimeStr);
        tvEndTimeValue.setText(endTimeStr.isEmpty() ? "Aucune" : endTimeStr);
        tvLocationValue.setText(locationStr.isEmpty() ? "Ajouter un lieu" : locationStr);
        tvDescriptionValue.setText(descriptionStr.isEmpty() ? "Ajouter une description" : descriptionStr);
        tvReminderValue.setText(reminderLabel(reminderMinutes));

        if (startTimeStr.isEmpty()) {
            tvDateTimeSummary.setText("Pas d'heure définie");
        } else if (endTimeStr.isEmpty()) {
            tvDateTimeSummary.setText(dateStr + " · " + startTimeStr);
        } else {
            tvDateTimeSummary.setText(dateStr + " · " + startTimeStr + " – " + endTimeStr);
        }
    }

    private String reminderLabel(int m) {
        if (m < 0) return "Aucun rappel";
        if (m == 0) return "À l'heure";
        if (m == 60) return "1 heure avant";
        if (m == 1440) return "1 jour avant";
        return m + " minutes avant";
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr));
        } catch (Exception ignored) {}

        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth);
            dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(chosen.getTime());
            refreshLabels();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickTime(boolean isStart) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_pick_time, null);
        CheckBox cbNoTime = dialogView.findViewById(R.id.cbNoTime);
        TimePicker timePicker = dialogView.findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);

        String current = isStart ? startTimeStr : endTimeStr;
        if (current == null || current.isEmpty()) {
            cbNoTime.setChecked(true);
            timePicker.setEnabled(false);
        } else {
            try {
                String[] p = current.split(":");
                timePicker.setHour(Integer.parseInt(p[0]));
                timePicker.setMinute(Integer.parseInt(p[1]));
            } catch (Exception ignored) {}
        }

        cbNoTime.setOnCheckedChangeListener((buttonView, isChecked) -> timePicker.setEnabled(!isChecked));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isStart ? "Heure de début" : "Heure de fin")
                .setView(dialogView)
                .setPositiveButton("OK", (d, w) -> {
                    if (cbNoTime.isChecked()) {
                        if (isStart) startTimeStr = "";
                        else endTimeStr = "";
                    } else {
                        String formatted = String.format(Locale.getDefault(), "%02d:%02d",
                                timePicker.getHour(), timePicker.getMinute());
                        if (isStart) startTimeStr = formatted;
                        else endTimeStr = formatted;
                    }
                    refreshLabels();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void pickLocation() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null);
        EditText input = dialogView.findViewById(R.id.editDialogInput);
        input.setHint("Salle B, Bistrot Central...");
        input.setText(locationStr);
        input.requestFocus();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(
                    android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Lieu")
                .setView(dialogView)
                .setPositiveButton("OK", (d, w) -> {
                    locationStr = input.getText().toString().trim();
                    refreshLabels();
                })
                .setNegativeButton("Annuler", null)
                .show();

    }

    private void pickDescription() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null);
        EditText input = dialogView.findViewById(R.id.editDialogInput);
        input.setHint("Notes ou détails complémentaires...");
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(3);
        input.setGravity(Gravity.TOP);
        input.setText(descriptionStr);
        input.requestFocus();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(
                    android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Description")
                .setView(dialogView)
                .setPositiveButton("OK", (d, w) -> {
                    descriptionStr = input.getText().toString().trim();
                    refreshLabels();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void pickReminder() {
        final int[] values = {-1, 0, 5, 10, 30, 60, 1440};
        final String[] labels = {
                "Aucun rappel",
                "À l'heure de l'événement",
                "5 minutes avant",
                "10 minutes avant",
                "30 minutes avant",
                "1 heure avant",
                "1 jour avant"
        };
        int checked = 3;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == reminderMinutes) checked = i;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Rappel")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    reminderMinutes = values[which];
                    refreshLabels();
                    d.dismiss();
                })
                .show();
    }

    private void confirmDelete() {
        if (existing == null || onDelete == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Supprimer cet événement ?")
                .setMessage("« " + existing.title + " » sera définitivement supprimé.\n\nCette action est irréversible.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    onDelete.run();
                    dismiss();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void save() {
        String title = editTitle.getText().toString().trim();
        if (title.isEmpty()) {
            tvTitleError.setVisibility(View.VISIBLE);
            return;
        }

        Event result = (existing != null) ? existing : new Event();
        result.title = title;
        result.date = dateStr;
        result.startTime = startTimeStr.isEmpty() ? null : startTimeStr;
        result.endTime = endTimeStr.isEmpty() ? null : endTimeStr;
        result.location = locationStr.isEmpty() ? null : locationStr;
        result.description = descriptionStr.isEmpty() ? null : descriptionStr;
        result.reminderMinutes = reminderMinutes;
        result.isImportant = isImportant;
        result.isDone = isDone;

        callback.onSaved(result);
        dismiss();
    }
}