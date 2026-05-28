package com.example.lab5_20216352;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class EventStorage {

    private static final String PREFS = "events_prefs";
    private static final String KEY_EVENTS = "events_list";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public EventStorage(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Event> getEvents() {
        String json = prefs.getString(KEY_EVENTS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Event>>() {}.getType();
        List<Event> events = gson.fromJson(json, type);
        return events != null ? events : new ArrayList<>();
    }

    private void saveAll(List<Event> events) {
        prefs.edit().putString(KEY_EVENTS, gson.toJson(events)).apply();
    }

    /** Inserta si es nuevo, o reemplaza si ya existe el id. */
    public void saveEvent(Event event) {
        List<Event> events = getEvents();
        boolean replaced = false;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).id == event.id) {
                events.set(i, event);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            events.add(event);
        }
        saveAll(events);
    }

    public void deleteEvent(long id) {
        List<Event> events = getEvents();
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).id == id) {
                events.remove(i);
                break;
            }
        }
        saveAll(events);
    }
}
