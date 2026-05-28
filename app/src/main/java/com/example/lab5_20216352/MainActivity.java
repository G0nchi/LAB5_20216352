package com.example.lab5_20216352;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements EventAdapter.Listener {

    private EventStorage storage;
    private RecyclerView recycler;
    private TextView emptyMessage;
    private EventAdapter adapter;
    private List<Event> events;

    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new EventStorage(this);
        NotificationHelper.createChannels(this);
        requestNotificationPermission();

        recycler = findViewById(R.id.recyclerEvents);
        emptyMessage = findViewById(R.id.emptyMessage);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, EventFormActivity.class)));

        Button btnCalendar = findViewById(R.id.btnCalendar);
        btnCalendar.setOnClickListener(v ->
                startActivity(new Intent(this, CalendarActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        events = storage.getEvents();
        events.sort((a, b) -> Long.compare(
                a.getNextOccurrence().getTimeInMillis(),
                b.getNextOccurrence().getTimeInMillis()));

        adapter = new EventAdapter(events, this);
        recycler.setAdapter(adapter);

        boolean empty = events.isEmpty();
        emptyMessage.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(this, EventFormActivity.class);
        intent.putExtra(EventFormActivity.EXTRA_EVENT, event);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar evento")
                .setMessage("Eliminar \"" + event.name + "\"?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    NotificationHelper.cancelNotification(this, event);
                    storage.deleteEvent(event.id);
                    loadEvents();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
