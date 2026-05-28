package com.example.lab5_20216352;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity implements EventAdapter.Listener {

    private static final String[] MONTHS = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
            "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    private static final String[] WEEK = {"L", "M", "X", "J", "V", "S", "D"};

    private EventStorage storage;
    private List<Event> events;

    private TextView txtMonth, txtSelectedDay, emptyCalendar;
    private GridLayout grid;
    private LinearLayout weekHeader;
    private RecyclerView recycler;

    private final Calendar displayed = Calendar.getInstance();
    private final Calendar selected = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar);
        setTitle(R.string.calendar);

        View root = findViewById(R.id.calendarRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        storage = new EventStorage(this);

        txtMonth = findViewById(R.id.txtMonth);
        txtSelectedDay = findViewById(R.id.txtSelectedDay);
        emptyCalendar = findViewById(R.id.emptyCalendar);
        grid = findViewById(R.id.calendarGrid);
        weekHeader = findViewById(R.id.weekHeader);
        recycler = findViewById(R.id.recyclerCalendar);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnPrevMonth).setOnClickListener(v -> {
            displayed.add(Calendar.MONTH, -1);
            buildCalendar();
        });
        findViewById(R.id.btnNextMonth).setOnClickListener(v -> {
            displayed.add(Calendar.MONTH, 1);
            buildCalendar();
        });

        buildWeekHeader();
    }

    @Override
    protected void onResume() {
        super.onResume();
        events = storage.getEvents();
        buildCalendar();
        showEventsFrom(selected);
    }

    private void buildWeekHeader() {
        weekHeader.removeAllViews();
        for (String w : WEEK) {
            TextView tv = new TextView(this);
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            tv.setGravity(Gravity.CENTER);
            tv.setText(w);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            weekHeader.addView(tv);
        }
    }

    private void buildCalendar() {
        txtMonth.setText(String.format(Locale.getDefault(), "%s %d",
                MONTHS[displayed.get(Calendar.MONTH)], displayed.get(Calendar.YEAR)));
        grid.removeAllViews();

        int monthYear = displayed.get(Calendar.YEAR);
        int monthIndex = displayed.get(Calendar.MONTH); // 0-based
        int monthOneBased = monthIndex + 1;

        Calendar first = Calendar.getInstance();
        first.set(monthYear, monthIndex, 1);
        int dow = first.get(Calendar.DAY_OF_WEEK);   // Sun=1..Sat=7
        int offset = (dow + 5) % 7;                  // Mon=0..Sun=6
        int daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH);

        int cellWidth = getResources().getDisplayMetrics().widthPixels / 7;

        // celdas vacias antes del dia 1
        for (int i = 0; i < offset; i++) {
            grid.addView(emptyCell(cellWidth));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            View cell = LayoutInflater.from(this)
                    .inflate(R.layout.item_calendar_day, grid, false);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = cellWidth;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            cell.setLayoutParams(lp);

            TextView number = cell.findViewById(R.id.dayNumber);
            LinearLayout dots = cell.findViewById(R.id.dotContainer);
            number.setText(String.valueOf(day));

            boolean hasAnnual = false, hasOnce = false;
            for (Event e : events) {
                if (e.month != monthOneBased || e.day != day) continue;
                if (e.isAnnual()) {
                    hasAnnual = true;
                } else if (e.year == monthYear) {
                    hasOnce = true;
                }
            }
            if (hasAnnual) dots.addView(makeDot(R.color.event_annual));
            if (hasOnce) dots.addView(makeDot(R.color.event_once));

            // resaltar el dia seleccionado
            if (selected.get(Calendar.YEAR) == monthYear
                    && selected.get(Calendar.MONTH) == monthIndex
                    && selected.get(Calendar.DAY_OF_MONTH) == day) {
                number.setTextColor(ContextCompat.getColor(this, R.color.primary));
                number.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            }

            final int fDay = day;
            cell.setOnClickListener(v -> {
                selected.set(monthYear, monthIndex, fDay, 0, 0, 0);
                selected.set(Calendar.MILLISECOND, 0);
                buildCalendar();
                showEventsFrom(selected);
            });

            grid.addView(cell);
        }
    }

    private View emptyCell(int width) {
        View v = new View(this);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = width;
        lp.height = 1;
        v.setLayoutParams(lp);
        return v;
    }

    private View makeDot(int colorRes) {
        View dot = new View(this);
        int size = (int) (8 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMargins(3, 0, 3, 0);
        dot.setLayoutParams(lp);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(ContextCompat.getColor(this, colorRes));
        dot.setBackground(shape);
        return dot;
    }

    private void showEventsFrom(Calendar day) {
        Calendar start = (Calendar) day.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        long startMillis = start.getTimeInMillis();

        Calendar today = Calendar.getInstance();
        boolean isToday = today.get(Calendar.YEAR) == day.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == day.get(Calendar.DAY_OF_YEAR);
        txtSelectedDay.setText(isToday ? "Eventos desde hoy"
                : String.format(Locale.getDefault(), "Eventos desde %02d/%02d/%d",
                day.get(Calendar.DAY_OF_MONTH), day.get(Calendar.MONTH) + 1, day.get(Calendar.YEAR)));

        List<Event> filtered = new ArrayList<>();
        for (Event e : events) {
            if (e.getNextOccurrence().getTimeInMillis() >= startMillis) {
                filtered.add(e);
            }
        }
        filtered.sort((a, b) -> Long.compare(
                a.getNextOccurrence().getTimeInMillis(),
                b.getNextOccurrence().getTimeInMillis()));

        recycler.setAdapter(new EventAdapter(filtered, this));

        boolean empty = filtered.isEmpty();
        emptyCalendar.setVisibility(empty ? View.VISIBLE : View.GONE);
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
                    events = storage.getEvents();
                    buildCalendar();
                    showEventsFrom(selected);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
