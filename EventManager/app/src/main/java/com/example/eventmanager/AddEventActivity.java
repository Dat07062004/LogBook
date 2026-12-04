package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddEventActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_NAME = "extra_event_name";
    public static final String EXTRA_EVENT_DATE = "extra_event_date";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_ORGANISER = "extra_event_organiser";
    public static final String EXTRA_EVENT_TYPE = "extra_event_type";

    private EditText nameInput;
    private EditText dateInput;
    private EditText locationInput;
    private EditText organiserInput;
    private Spinner eventTypeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_event);

        View rootView = findViewById(R.id.addEventRoot);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );
            return insets;
        });

        nameInput = findViewById(R.id.editEventName);
        dateInput = findViewById(R.id.editEventDate);
        locationInput = findViewById(R.id.editEventLocation);
        organiserInput = findViewById(R.id.editEventOrganiser);
        eventTypeSpinner = findViewById(R.id.spinnerEventType);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.event_types,
                R.layout.gothic_spinner_item
        );
        adapter.setDropDownViewResource(R.layout.gothic_spinner_dropdown_item);
        eventTypeSpinner.setAdapter(adapter);

        dateInput.setFocusable(false);
        dateInput.setClickable(true);
        dateInput.setOnClickListener(v -> showDatePicker());

        Button backButton = findViewById(R.id.buttonBack);
        backButton.setOnClickListener(v -> finish());

        Button cancelButton = findViewById(R.id.buttonCancel);
        cancelButton.setOnClickListener(v -> finish());

        Button saveButton = findViewById(R.id.buttonSaveEvent);
        saveButton.setOnClickListener(v -> validateEvent());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.UK, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    dateInput.setText(date);
                    dateInput.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void validateEvent() {
        String name = nameInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String organiser = organiserInput.getText().toString().trim();

        nameInput.setError(null);
        dateInput.setError(null);
        locationInput.setError(null);
        organiserInput.setError(null);

        if (name.isEmpty()) {
            nameInput.setError("Please enter the event name.");
            nameInput.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            dateInput.setError("Please select an event date.");
            dateInput.requestFocus();
            Toast.makeText(this, "Please select an event date.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidDate(date)) {
            dateInput.setError("Please select a valid event date.");
            dateInput.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            locationInput.setError("Please enter the event location.");
            locationInput.requestFocus();
            return;
        }

        if (organiser.isEmpty()) {
            organiserInput.setError("Please enter the event organiser.");
            organiserInput.requestFocus();
            return;
        }

        if (eventTypeSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select an event type.", Toast.LENGTH_SHORT).show();
            eventTypeSpinner.requestFocus();
            return;
        }

        String type = eventTypeSpinner.getSelectedItem().toString();

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_EVENT_NAME, name);
        resultIntent.putExtra(EXTRA_EVENT_DATE, date);
        resultIntent.putExtra(EXTRA_EVENT_LOCATION, location);
        resultIntent.putExtra(EXTRA_EVENT_ORGANISER, organiser);
        resultIntent.putExtra(EXTRA_EVENT_TYPE, type);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private boolean isValidDate(String date) {
        if (!date.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.UK);
        format.setLenient(false);
        try {
            format.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}
