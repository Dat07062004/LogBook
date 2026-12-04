package com.example.eventmanager;

import android.content.Intent;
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
    private ActivityResultLauncher<Intent> addEventLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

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
        eventAdapter = new EventAdapter(eventList);
        eventRecyclerView.setAdapter(eventAdapter);

        addEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        Event event = new Event(
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_NAME),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_DATE),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_LOCATION),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_ORGANISER),
                                data.getStringExtra(AddEventActivity.EXTRA_EVENT_TYPE)
                        );
                        eventList.add(event);
                        eventAdapter.notifyItemInserted(eventList.size() - 1);
                        updateEventCount();
                        updateEmptyState();
                        Toast.makeText(this, "Event added successfully.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        updateEventCount();
        updateEmptyState();

        Button addEventButton = findViewById(R.id.buttonAddEvent);
        addEventButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            addEventLauncher.launch(intent);
        });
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