package com.example.eventmanager;

import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Event> eventList = new ArrayList<>();
    private EventAdapter eventAdapter;
    private DatabaseHelper databaseHelper;
    private ActivityResultLauncher<Intent> addEventLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        View rootView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + 20,
                    systemBars.top + 20,
                    systemBars.right + 20,
                    systemBars.bottom + 20
            );
            return insets;
        });

        RecyclerView eventRecyclerView = findViewById(R.id.eventRecyclerView);
        eventRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter(eventList, new EventAdapter.OnEventActionListener() {
            @Override
            public void onEditClick(Event event) {
                Intent editIntent = new Intent(MainActivity.this, AddEventActivity.class);
                editIntent.putExtra(AddEventActivity.EXTRA_EVENT_ID, event.getId());
                addEventLauncher.launch(editIntent);
            }

            @Override
            public void onDeleteClick(Event event) {
                confirmDelete(event);
            }
        });
        eventRecyclerView.setAdapter(eventAdapter);

        addEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        String status = data.getStringExtra(AddEventActivity.EXTRA_EVENT_STATUS);
                        if (status == null) {
                            status = "Upcoming";
                        }
                        int eventId = data.getIntExtra(AddEventActivity.EXTRA_EVENT_ID, -1);
                        Event event = new Event(
                                eventId,
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_NAME),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_DATE),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_LOCATION),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_ORGANISER),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_TYPE),
                                status
                        );
                        try {
                            if (eventId >= 0) {
                                int updatedRows = databaseHelper.updateEvent(event);
                                if (updatedRows > 0) {
                                    reloadEventList();
                                    Toast.makeText(this, "Event updated successfully.", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this, "Could not update event. Please try again.", Toast.LENGTH_LONG).show();
                                }
                            } else {
                                long insertedId = databaseHelper.insertEvent(event);
                                if (insertedId > 0) {
                                    reloadEventList();
                                    Toast.makeText(this, "Event added successfully.", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this, "Could not save event. Please try again.", Toast.LENGTH_LONG).show();
                                }
                            }
                        } catch (SQLiteException exception) {
                            Toast.makeText(this, "Database error: could not save or update event.", Toast.LENGTH_LONG).show();
                        }
                    }
                }
        );

        reloadEventList();

        Button addEventButton = findViewById(R.id.buttonAddEvent);
        addEventButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            addEventLauncher.launch(intent);
        });
    }

    private void confirmDelete(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete \"" + event.getName() + "\"?")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Delete", (dialog, which) -> deleteEvent(event))
                .show();
    }

    private void deleteEvent(Event event) {
        try {
            int deletedRows = databaseHelper.deleteEvent(event.getId());
            if (deletedRows > 0) {
                reloadEventList();
                Toast.makeText(this, "Event deleted successfully.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Could not delete event. Please try again.", Toast.LENGTH_LONG).show();
            }
        } catch (SQLiteException exception) {
            Toast.makeText(this, "Database error: could not delete event.", Toast.LENGTH_LONG).show();
        }
    }

    private void reloadEventList() {
        try {
            ArrayList<Event> savedEvents = databaseHelper.getAllEvents();
            eventList.clear();
            eventList.addAll(savedEvents);
            eventAdapter.notifyDataSetChanged();
            updateEventCount();
            updateEmptyState();
        } catch (SQLiteException exception) {
            Toast.makeText(this, "Database error: could not load events.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private void updateEventCount() {
        TextView eventCount = findViewById(R.id.textEventCount);
        int count = eventList.size();
        eventCount.setText(count == 1 ? "1 event" : count + " events");
    }

    private void updateEmptyState() {
        TextView emptyState = findViewById(R.id.textEmptyEvents);
        emptyState.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
    }
}