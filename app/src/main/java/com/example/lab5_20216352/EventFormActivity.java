package com.example.lab5_20216352;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class EventFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT = "extra_event";

    private EditText editName;
    private Button btnPickDate, btnPickTime, btnClearTime, btnSave;
    private RadioGroup radioPeriod;
    private Spinner spinnerNotify;

    private EventStorage storage;
    private Event editing;

    private boolean dateSet = false;
    private int year, month, day; // month 1-based
    private boolean hasTime = false;
    private int hour, minute;

    private final int[] notifyOptions = {7, 3, 1, 0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.formRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        storage = new EventStorage(this);

        editName = findViewById(R.id.editName);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnClearTime = findViewById(R.id.btnClearTime);
        btnSave = findViewById(R.id.btnSave);
        radioPeriod = findViewById(R.id.radioPeriod);
        spinnerNotify = findViewById(R.id.spinnerNotify);

        String[] labels = {"1 semana antes", "3 dias antes", "1 dia antes", "El mismo dia"};
        spinnerNotify.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels));
        spinnerNotify.setSelection(2); // 1 dia antes por defecto

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnClearTime.setOnClickListener(v -> {
            hasTime = false;
            btnPickTime.setText("Seleccionar hora");
        });
        btnSave.setOnClickListener(v -> save());

        Object extra = getIntent().getSerializableExtra(EXTRA_EVENT);
        if (extra instanceof Event) {
            editing = (Event) extra;
            populate(editing);
            setTitle(R.string.edit_event);
        } else {
            setTitle(R.string.add_event);
        }
    }

    private void populate(Event e) {
        editName.setText(e.name);
        year = e.year;
        month = e.month;
        day = e.day;
        dateSet = true;
        btnPickDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", day, month, year));
        if (e.hasTime) {
            hasTime = true;
            hour = e.hour;
            minute = e.minute;
            btnPickTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
        }
        radioPeriod.check(e.isAnnual() ? R.id.radioAnnual : R.id.radioOnce);
        for (int i = 0; i < notifyOptions.length; i++) {
            if (notifyOptions[i] == e.notifyDaysBefore) {
                spinnerNotify.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        if (dateSet) {
            c.set(year, month - 1, day);
        }
        new DatePickerDialog(this, (view, y, m, d) -> {
            year = y;
            month = m + 1;
            day = d;
            dateSet = true;
            btnPickDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", d, m + 1, y));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        int h = hasTime ? hour : c.get(Calendar.HOUR_OF_DAY);
        int min = hasTime ? minute : c.get(Calendar.MINUTE);
        new TimePickerDialog(this, (view, hh, mm) -> {
            hour = hh;
            minute = mm;
            hasTime = true;
            btnPickTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hh, mm));
        }, h, min, true).show();
    }

    private void save() {
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            editName.setError("Ingrese un nombre");
            return;
        }
        if (!dateSet) {
            Toast.makeText(this, "Seleccione una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        Event event = (editing != null) ? editing : new Event();
        event.name = name;
        event.year = year;
        event.month = month;
        event.day = day;
        event.hasTime = hasTime;
        event.hour = hasTime ? hour : 0;
        event.minute = hasTime ? minute : 0;
        event.periodicity = (radioPeriod.getCheckedRadioButtonId() == R.id.radioAnnual)
                ? Event.PERIOD_ANNUAL : Event.PERIOD_ONCE;
        event.notifyDaysBefore = notifyOptions[spinnerNotify.getSelectedItemPosition()];

        // Al editar: cancelar la notificacion previa antes de reprogramar.
        NotificationHelper.cancelNotification(this, event);
        storage.saveEvent(event);
        NotificationHelper.scheduleNotification(this, event);

        Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show();
        finish();
    }
}
