package com.example.lab5_20216352;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Locale;

public class Event implements Serializable {

    public static final String PERIOD_ONCE = "once";
    public static final String PERIOD_ANNUAL = "annual";

    public long id;
    public String name;
    public int year;
    public int month;
    public int day;
    public boolean hasTime;
    public int hour;
    public int minute;
    public String periodicity = PERIOD_ONCE;
    public int notifyDaysBefore = 1;

    public Event() {
        this.id = System.currentTimeMillis();
    }

    public boolean isAnnual() {
        return PERIOD_ANNUAL.equals(periodicity);
    }

    /** Fecha/hora del evento (la mas proxima si es anual). */
    public Calendar getNextOccurrence() {
        Calendar now = Calendar.getInstance();
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month - 1);
        c.set(Calendar.DAY_OF_MONTH, day);
        if (hasTime) {
            c.set(Calendar.HOUR_OF_DAY, hour);
            c.set(Calendar.MINUTE, minute);
        } else {
            c.set(Calendar.HOUR_OF_DAY, 9);
            c.set(Calendar.MINUTE, 0);
        }
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (isAnnual()) {
            while (c.before(now)) {
                c.add(Calendar.YEAR, 1);
            }
        }
        return c;
    }

    /** Hora del dia en que se dispara el recordatorio (no depende de la hora del evento). */
    public static final int REMINDER_HOUR = 9;

    /** Momento en que debe dispararse la notificacion: a las 9:00 del dia calculado. */
    public long getNotificationTimeMillis() {
        Calendar c = getNextOccurrence();
        c.add(Calendar.DAY_OF_MONTH, -notifyDaysBefore);
        c.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public String getFormattedDate() {
        String[] months = {"ene", "feb", "mar", "abr", "may", "jun",
                "jul", "ago", "sep", "oct", "nov", "dic"};
        String base = String.format(Locale.getDefault(), "%02d %s %d",
                day, months[(month - 1) % 12], year);
        if (hasTime) {
            base += String.format(Locale.getDefault(), " - %02d:%02d", hour, minute);
        }
        return base;
    }

    /** Texto de tiempo restante hasta la proxima ocurrencia. */
    public String getTimeRemaining() {
        long target = getNextOccurrence().getTimeInMillis();
        long diff = target - System.currentTimeMillis();
        if (diff <= 0) {
            return "Evento pasado";
        }
        long days = diff / (1000L * 60 * 60 * 24);
        long hours = (diff / (1000L * 60 * 60)) % 24;
        if (days > 0) {
            return "Faltan " + days + " dia(s) y " + hours + " hora(s)";
        }
        long minutes = (diff / (1000L * 60)) % 60;
        return "Faltan " + hours + " hora(s) y " + minutes + " min";
    }

    public String getNotifyLabel() {
        switch (notifyDaysBefore) {
            case 7: return "1 semana antes";
            case 3: return "3 dias antes";
            case 0: return "El mismo dia";
            default: return "1 dia antes";
        }
    }
}
